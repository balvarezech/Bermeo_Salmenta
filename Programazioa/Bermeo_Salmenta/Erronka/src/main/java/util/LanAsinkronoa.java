package util;

import javax.swing.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * UI haria (EDT) blokeatu gabe atzeko planoan datu-baseko lanak exekutatzeko laguntzailea.
 * Gako bakoitzerako sekuentzia-zenbakiak kudeatzen ditu, erantzun zaharrek berrienak gainidatzi ez ditzaten.
 */
public final class LanAsinkronoa {

    private static final Map<String, AtomicLong> SEKUENTZIAK = new ConcurrentHashMap<>();

    private LanAsinkronoa() {
    }

    /**
     * Atzeko planoan zeregin bat exekutatzen du {@link SwingWorker} erabiliz, eta EDT-an emaitza entregatzen du
     * baldin eta tartean gako bererako eskaera berriagorik abiarazi ez bada.
     */
    public static <T> SwingWorker<T, Void> exekutatu(
            String gakoa,
            Supplier<T> atzekoLana,
            Consumer<T> onArrakasta,
            Consumer<Throwable> onErrorea) {
        final String gakoGarbia = (gakoa == null || gakoa.isEmpty()) ? "_lehenetsia" : gakoa;
        final long nireSekuentzia = SEKUENTZIAK
                .computeIfAbsent(gakoGarbia, k -> new AtomicLong(0))
                .incrementAndGet();

        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() {
                return atzekoLana.get();
            }

            @Override
            protected void done() {
                if (!daAzkenSekuentzia(gakoGarbia, nireSekuentzia)) {
                    return;
                }
                try {
                    T emaitza = get();
                    if (onArrakasta != null) {
                        onArrakasta.accept(emaitza);
                    }
                } catch (Exception ex) {
                    Throwable kausa = ex.getCause() != null ? ex.getCause() : ex;
                    if (onErrorea != null) {
                        onErrorea.accept(kausa);
                    }
                }
            }
        };
        worker.execute();
        return worker;
    }

    /**
     * Gako baterako sekuentzia berri bat eskatzen du (aurreko lanak zaharkitutzat jo daitezen).
     */
    public static long hurrengoSekuentzia(String gakoa) {
        String gakoGarbia = (gakoa == null || gakoa.isEmpty()) ? "_lehenetsia" : gakoa;
        return SEKUENTZIAK.computeIfAbsent(gakoGarbia, k -> new AtomicLong(0)).incrementAndGet();
    }

    /**
     * Emandako sekuentzia gako horren azkenengoa den ala ez egiaztatzen du.
     */
    public static boolean daAzkenSekuentzia(String gakoa, long sekuentzia) {
        String gakoGarbia = (gakoa == null || gakoa.isEmpty()) ? "_lehenetsia" : gakoa;
        AtomicLong counter = SEKUENTZIAK.get(gakoGarbia);
        return counter != null && counter.get() == sekuentzia;
    }

    /**
     * Bilaketa bizietarako errepikapenik gabeko atzerapen-tenporizadorea (debounce) sortzen du.
     */
    public static Timer sortuDebounceTimer(int milisegundoak, Runnable ekintza) {
        Timer timer = new Timer(Math.max(10, milisegundoak), e -> {
            if (ekintza != null) {
                ekintza.run();
            }
        });
        timer.setRepeats(false);
        return timer;
    }
}
