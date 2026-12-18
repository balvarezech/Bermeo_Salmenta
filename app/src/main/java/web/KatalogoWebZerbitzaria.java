package web;

import Logger.LoggerHtml;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import dao.Konexioa;
import dao.ProduktuaDAO;
import model.ProduktuAukera;
import util.IrudiKudeatzailea;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bermeoko Udalaren produktu-katalogo publikoa eskaintzen duen HTTP zerbitzari arina.
 * Aplikazioarekin batera atzeko planoan zein modu autonomoan abiaraz daiteke.
 */
public class KatalogoWebZerbitzaria {

    private static final int DEFAULT_PORT = 8080;
    private static final int MAX_PORT_TRIES = 11;

    private static volatile KatalogoWebZerbitzaria instantziaAktiboa;

    private final int requestedPort;
    private final ProduktuaDAO prodDao;
    private HttpServer server;
    private ExecutorService executor;
    private volatile int actualPort = -1;

    public KatalogoWebZerbitzaria(int port) {
        this(port, new ProduktuaDAO());
    }

    public KatalogoWebZerbitzaria(int port, ProduktuaDAO prodDao) {
        this.requestedPort = Math.max(0, port);
        this.prodDao = prodDao != null ? prodDao : new ProduktuaDAO();
    }

    public synchronized void start() throws IOException {
        if (server != null) {
            return;
        }
        server = HttpServer.create(new InetSocketAddress(requestedPort), 0);
        actualPort = server.getAddress().getPort();

        server.createContext("/", this::handleRootOrStatic);
        server.createContext("/index.html", this::handleRootOrStatic);
        server.createContext("/styles.css", this::handleRootOrStatic);
        server.createContext("/app.js", this::handleRootOrStatic);
        server.createContext("/assets/logo.jpg", this::handleRootOrStatic);
        server.createContext("/api/productos", this::handleApi);

        AtomicInteger threadCounter = new AtomicInteger(1);
        ThreadFactory tf = r -> {
            Thread t = new Thread(r, "bermeo-web-" + threadCounter.getAndIncrement());
            t.setDaemon(true);
            return t;
        };
        executor = Executors.newFixedThreadPool(4, tf);
        server.setExecutor(executor);
        server.start();
    }

    public synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
        actualPort = -1;
    }

    public int getActualPort() {
        return actualPort;
    }

    public String getBaseUrl() {
        return actualPort > 0 ? "http://localhost:" + actualPort : "";
    }

    public static synchronized boolean abiaraziAtzekoPlanoan() {
        if (instantziaAktiboa != null && instantziaAktiboa.server != null) {
            return true;
        }
        int basePort = irakurriPortua();
        for (int offset = 0; offset < MAX_PORT_TRIES; offset++) {
            int candidate = basePort + offset;
            KatalogoWebZerbitzaria srv = new KatalogoWebZerbitzaria(candidate);
            try {
                srv.start();
                instantziaAktiboa = srv;
                LoggerHtml.logActivity("Web katalogoaren zerbitzaria martxan: " + srv.getBaseUrl());
                return true;
            } catch (IOException ignored) {
                srv.stop();
            }
        }
        LoggerHtml.logError("Ezin izan da web katalogoaren zerbitzaria abiarazi (" + basePort + ".." + (basePort + MAX_PORT_TRIES - 1) + ")", null);
        return false;
    }

    public static synchronized void gelditu() {
        if (instantziaAktiboa != null) {
            instantziaAktiboa.stop();
            instantziaAktiboa = null;
        }
    }

    public static synchronized boolean isAktibo() {
        return instantziaAktiboa != null && instantziaAktiboa.server != null && instantziaAktiboa.actualPort > 0;
    }

    public static synchronized int getPort() {
        return isAktibo() ? instantziaAktiboa.actualPort : -1;
    }

    public static synchronized String getUrl() {
        return isAktibo() ? instantziaAktiboa.getBaseUrl() : "";
    }

    private static int irakurriPortua() {
        String env = System.getenv("WEB_PORT");
        if (env != null && !env.trim().isEmpty()) {
            try {
                int p = Integer.parseInt(env.trim());
                if (p > 0 && p <= 65535) {
                    return p;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        File cfgFile = Konexioa.getConfigFile();
        if (cfgFile != null && cfgFile.exists()) {
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(cfgFile)) {
                props.load(fis);
                String propPort = props.getProperty("web.port", "").trim();
                if (!propPort.isEmpty()) {
                    int p = Integer.parseInt(propPort);
                    if (p > 0 && p <= 65535) {
                        return p;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return DEFAULT_PORT;
    }

    public static void main(String[] args) {
        Konexioa.kargatuKonfigurazioa();
        int port = irakurriPortua();
        if (args != null && args.length > 0) {
            try {
                port = Integer.parseInt(args[0].trim());
            } catch (NumberFormatException ignored) {
            }
        }

        if (!abiaraziAtzekoPlanoan()) {
            System.err.println("[ERROREA / ERROR] Ezin izan da web zerbitzaria abiarazi " + port + " portuan.");
            System.exit(1);
        }

        String url = getUrl();
        System.out.println("============================================================================");
        System.out.println("  Bermeoko Udala - Web Katalogoa / Catalogo Web");
        System.out.println("  URL: " + url);
        System.out.println("  Sakatu Ctrl+C gelditzeko / Pulsa Ctrl+C para detener.");
        System.out.println("============================================================================");

        CountDownLatch latch = new CountDownLatch(1);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            gelditu();
            latch.countDown();
        }));
        try {
            latch.await();
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            gelditu();
        }
    }

    private void handleRootOrStatic(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
            bidaliHutsa(exchange, 405);
            return;
        }
        String path = exchange.getRequestURI().getPath();
        if ("/".equals(path) || "/index.html".equals(path)) {
            bidaliClasspathBaliabidea(exchange, "/web/index.html", "text/html; charset=UTF-8", "no-cache");
        } else if ("/styles.css".equals(path)) {
            bidaliClasspathBaliabidea(exchange, "/web/styles.css", "text/css; charset=UTF-8", "no-cache");
        } else if ("/app.js".equals(path)) {
            bidaliClasspathBaliabidea(exchange, "/web/app.js", "application/javascript; charset=UTF-8", "no-cache");
        } else if ("/assets/logo.jpg".equals(path)) {
            bidaliClasspathBaliabidea(exchange, "/img/bermeo_logo.jpg", "image/jpeg", "public, max-age=3600");
        } else {
            bidaliTestua(exchange, 404, "text/plain; charset=UTF-8", "Not found");
        }
    }

    private void handleApi(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
            bidaliHutsa(exchange, 405);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if ("/api/productos".equals(path) || "/api/productos/".equals(path)) {
            handleApiProductos(exchange);
            return;
        }

        String prefix = "/api/productos/";
        String suffix = "/imagen";
        if (path.startsWith(prefix) && path.endsWith(suffix) && path.length() > prefix.length() + suffix.length()) {
            String rawId = path.substring(prefix.length(), path.length() - suffix.length());
            String id = URLDecoder.decode(rawId, StandardCharsets.UTF_8);
            handleApiImagen(exchange, id);
            return;
        }

        bidaliTestua(exchange, 404, "application/json; charset=UTF-8", "{\"error\":\"Not found\"}");
    }

    private void handleApiProductos(HttpExchange exchange) throws IOException {
        if (!Konexioa.isConnected()) {
            bidaliJson(exchange, 503, "{\"error\":\"Database unavailable\",\"products\":[]}");
            return;
        }

        List<ProduktuAukera> produktuak = prodDao.lortuProduktuAukerak();
        StringBuilder sb = new StringBuilder();
        sb.append("{\"entity\":\"Bermeoko Udala\",\"updatedAt\":\"")
          .append(escapeJson(Instant.now().toString()))
          .append("\",\"products\":[");

        for (int i = 0; i < produktuak.size(); i++) {
            ProduktuAukera p = produktuak.get(i);
            if (i > 0) {
                sb.append(',');
            }
            String id = p.getId() != null ? p.getId() : "";
            boolean hasImg = p.isBaduIrudia();
            String imgUrl = hasImg
                    ? "/api/productos/" + URLEncoder.encode(id, StandardCharsets.UTF_8).replace("+", "%20") + "/imagen"
                    : null;

            sb.append('{')
              .append("\"id\":\"").append(escapeJson(id)).append('"')
              .append(",\"name\":\"").append(escapeJson(p.getIzena())).append('"')
              .append(",\"description\":\"").append(escapeJson(p.getDeskribapena())).append('"')
              .append(",\"price\":").append(String.format(Locale.US, "%.2f", p.getPrezioa()))
              .append(",\"stock\":").append(p.getStock())
              .append(",\"stockMin\":").append(p.getStockMinimoa())
              .append(",\"reserved\":").append(p.getErreserbatuta())
              .append(",\"available\":").append(p.getStockErabilgarria())
              .append(",\"category\":\"").append(escapeJson(p.getMota())).append('"')
              .append(",\"hasImage\":").append(hasImg)
              .append(",\"imageUrl\":").append(imgUrl != null ? ("\"" + escapeJson(imgUrl) + "\"") : "null")
              .append('}');
        }
        sb.append("]}");
        bidaliJson(exchange, 200, sb.toString());
    }

    private void handleApiImagen(HttpExchange exchange, String idProduktua) throws IOException {
        IrudiKudeatzailea.IrudiDatuak datuak = prodDao.lortuProduktuIrudia(idProduktua);
        if (datuak == null || datuak.getBytes().length == 0) {
            bidaliHutsa(exchange, 404);
            return;
        }
        byte[] bytes = datuak.getBytes();
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", datuak.getMimeType());
        headers.set("Cache-Control", "no-cache");
        if ("HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
            return;
        }
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void bidaliClasspathBaliabidea(HttpExchange exchange, String resourcePath, String contentType, String cacheControl) throws IOException {
        byte[] bytes;
        try (InputStream is = KatalogoWebZerbitzaria.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                bidaliTestua(exchange, 404, "text/plain; charset=UTF-8", "Resource not found: " + resourcePath);
                return;
            }
            bytes = is.readAllBytes();
        }
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", contentType);
        headers.set("Cache-Control", cacheControl);
        if ("HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
            return;
        }
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void bidaliJson(HttpExchange exchange, int status, String json) throws IOException {
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        bidaliTestua(exchange, status, "application/json; charset=UTF-8", json);
    }

    private void bidaliTestua(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        if ("HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(status, -1);
            exchange.close();
            return;
        }
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void bidaliHutsa(HttpExchange exchange, int status) throws IOException {
        exchange.sendResponseHeaders(status, -1);
        exchange.close();
    }

    static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\b':
                    out.append("\\b");
                    break;
                case '\f':
                    out.append("\\f");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        out.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                    break;
            }
        }
        return out.toString();
    }
}
