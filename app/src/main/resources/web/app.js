(() => {
    "use strict";

    const I18N = {
        eu: {
            "brand.name": "Bermeoko Udala",
            "brand.sub": "Katalogo Ofiziala",
            "status.live": "Zuzenean",
            "status.offline": "Lineaz kanpo",
            "btn.refresh": "Eguneratu",
            "hero.badge": "Bermeoko Udala · Bizkaia",
            "hero.title": "Bermeoko Produktu eta Oroigarrien Katalogoa",
            "hero.subtitle": "Ezagutu gure herriko historia, musika, kontserbak, ekitaldietarako sarrerak eta produktu ofizialak, stocka zuzenean kontsultatuz.",
            "search.placeholder": "Bilatu izena, deskribapena edo kodea...",
            "stat.total": "Produktu guztira",
            "stat.categories": "Kategoria",
            "stat.available": "Eskuragarri orain",
            "filter.available": "Eskuragarri bakarrik",
            "sort.label": "Ordenatu",
            "sort.name": "Izena (A–Z)",
            "sort.price.asc": "Prezioa: baxuenetik",
            "sort.price.desc": "Prezioa: altuenetik",
            "sort.stock.desc": "Stock gehien",
            "empty.title": "Ez da produkturik aurkitu",
            "empty.desc": "Saiatu beste bilaketa bat egiten edo iragazkiak garbitzen.",
            "offline.title": "Ezin izan da datu-basearekin konektatu",
            "offline.desc": "Egiaztatu MySQL datu-basea martxan dagoela eta sakatu Eguneratu.",
            "btn.reset": "Ikusi produktu guztiak",
            "modal.stock.total": "Stocka guztira",
            "modal.stock.reserved": "Erreserbatuta",
            "modal.stock.available": "Eskuragarri",
            "modal.pickup.info": "Bermeoko Udaleko salmenta-puntuan eskuragarri (Turismo Bulegoa / Kultur Etxea, Bermeo).",
            "footer.desc": "Herritar eta bisitarientzako udal produktu-katalogo ofiziala.",
            "footer.copy": "Bermeo Salmenta v2.0.0 · Bermeo (Bizkaia)",
            "footer.updated": "Azken sinkronizazioa: ",
            "results.summary": "{shown} / {total} produktu ikusgai",
            "stock.ok": "Eskuragarri",
            "stock.low": "Azken aleak",
            "stock.out": "Agortuta",
            "units.label": "{n} ale",
            "reserved.badge": "{n} erreserbatuta",
            "no.description": "Bermeoko Udaleko katalogo ofizialeko artikulua.",
            "cat.all": "Guztiak",
            "cat.liburua": "Liburua",
            "cat.cd": "CD",
            "cat.sarrera": "Sarrera",
            "cat.kontserba": "Kontserba",
            "cat.arropa": "Arropa",
            "cat.ticket": "Ticket",
            "cat.bestelakoak": "Bestelakoak"
        },
        es: {
            "brand.name": "Ayuntamiento de Bermeo",
            "brand.sub": "Catálogo Oficial",
            "status.live": "En directo",
            "status.offline": "Sin conexión",
            "btn.refresh": "Actualizar",
            "hero.badge": "Ayuntamiento de Bermeo · Bizkaia",
            "hero.title": "Catálogo de Productos y Recuerdos de Bermeo",
            "hero.subtitle": "Descubre libros locales, música tradicional, conservas, entradas para eventos y artículos municipales con stock actualizado al instante.",
            "search.placeholder": "Buscar por nombre, descripción o código...",
            "stat.total": "Productos totales",
            "stat.categories": "Categorías",
            "stat.available": "Disponibles ahora",
            "filter.available": "Solo disponibles",
            "sort.label": "Ordenar",
            "sort.name": "Nombre (A–Z)",
            "sort.price.asc": "Precio: menor a mayor",
            "sort.price.desc": "Precio: mayor a menor",
            "sort.stock.desc": "Mayor stock",
            "empty.title": "No se encontraron productos",
            "empty.desc": "Prueba con otro término de búsqueda o limpia los filtros activos.",
            "offline.title": "No se pudo conectar con la base de datos",
            "offline.desc": "Comprueba que la base de datos MySQL está iniciada y pulsa Actualizar.",
            "btn.reset": "Ver todos los productos",
            "modal.stock.total": "Stock total",
            "modal.stock.reserved": "Reservado",
            "modal.stock.available": "Disponible",
            "modal.pickup.info": "Disponible en el punto de venta municipal del Ayuntamiento de Bermeo (Oficina de Turismo / Kultur Etxea).",
            "footer.desc": "Catálogo municipal oficial para ciudadanía y visitantes.",
            "footer.copy": "Bermeo Salmenta v2.0.0 · Bermeo (Bizkaia)",
            "footer.updated": "Última sincronización: ",
            "results.summary": "Mostrando {shown} de {total} productos",
            "stock.ok": "Disponible",
            "stock.low": "Últimas uds.",
            "stock.out": "Agotado",
            "units.label": "{n} uds.",
            "reserved.badge": "{n} reservado",
            "no.description": "Artículo perteneciente al catálogo oficial del Ayuntamiento de Bermeo.",
            "cat.all": "Todos",
            "cat.liburua": "Libro",
            "cat.cd": "CD",
            "cat.sarrera": "Entrada",
            "cat.kontserba": "Conserva",
            "cat.arropa": "Ropa",
            "cat.ticket": "Ticket",
            "cat.bestelakoak": "Otros"
        }
    };

    const CATEGORY_ORDER = ["all", "liburua", "cd", "sarrera", "kontserba", "arropa", "ticket", "bestelakoak"];
    const CATEGORY_THEME = {
        liburua: { c1: "#002447", c2: "#003366", accent: "#fbbf24", icon: "book" },
        cd: { c1: "#001c3d", c2: "#004488", accent: "#93c5fd", icon: "disc" },
        sarrera: { c1: "#002b5c", c2: "#004488", accent: "#fde047", icon: "ticket" },
        kontserba: { c1: "#002447", c2: "#003d7a", accent: "#f59e0b", icon: "fish" },
        arropa: { c1: "#001833", c2: "#1e3a5f", accent: "#93c5fd", icon: "shirt" },
        ticket: { c1: "#002447", c2: "#004488", accent: "#fbbf24", icon: "ticket" },
        bestelakoak: { c1: "#001c3d", c2: "#003366", accent: "#93c5fd", icon: "anchor" }
    };

    let currentLang = localStorage.getItem("bermeo_web_lang") === "es" ? "es" : "eu";
    let allProducts = [];
    let activeCategory = "all";
    let cacheBust = Date.now();
    let dbOffline = false;

    const searchInput = document.getElementById("search-input");
    const clearSearchBtn = document.getElementById("btn-clear-search");
    const onlyAvailableChk = document.getElementById("chk-only-available");
    const sortSelect = document.getElementById("sort-select");
    const categoryPillsEl = document.getElementById("category-pills");
    const productGridEl = document.getElementById("product-grid");
    const loadingGridEl = document.getElementById("loading-grid");
    const emptyStateEl = document.getElementById("empty-state");
    const resultsSummaryEl = document.getElementById("results-summary");
    const refreshBtn = document.getElementById("btn-refresh");
    const resetBtn = document.getElementById("btn-reset-filters");
    const syncStatusEl = document.getElementById("sync-status");
    const syncTextEl = document.getElementById("sync-text");
    const footerUpdatedEl = document.getElementById("footer-updated");

    const modalEl = document.getElementById("product-modal");
    const modalCloseBtn = document.getElementById("modal-close");

    function t(key) {
        return (I18N[currentLang] && I18N[currentLang][key]) || key;
    }

    function escapeHtml(str) {
        return String(str ?? "")
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function formatPrice(val) {
        const num = Number(val || 0);
        return num.toFixed(2).replace(".", ",") + " €";
    }

    function normalizeCategory(raw) {
        const clean = String(raw || "").trim().toLowerCase();
        return CATEGORY_THEME[clean] ? clean : "bestelakoak";
    }

    function categoryIconSvg(cat) {
        const type = (CATEGORY_THEME[cat] || CATEGORY_THEME.bestelakoak).icon;
        if (type === "book") {
            return `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>`;
        }
        if (type === "disc") {
            return `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><circle cx="12" cy="12" r="3"/></svg>`;
        }
        if (type === "ticket") {
            return `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 9V7a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v2a3 3 0 0 0 0 6v2a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-2a3 3 0 0 0 0-6z"/></svg>`;
        }
        if (type === "fish") {
            return `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M2 12s4-6 11-6 9 6 9 6-4 6-9 6S2 12 2 12z"/><circle cx="17" cy="11" r="1" fill="currentColor"/></svg>`;
        }
        if (type === "shirt") {
            return `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20.38 3.46 16 2a4 4 0 0 1-8 0L3.62 3.46a2 2 0 0 0-1.34 2.23l.58 3.47a1 1 0 0 0 .99.84H6v10c0 1.1.9 2 2 2h8a2 2 0 0 0 2-2V10h2.15a1 1 0 0 0 .99-.84l.58-3.47a2 2 0 0 0-1.34-2.23z"/></svg>`;
        }
        return `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="5" r="3"/><line x1="12" y1="8" x2="12" y2="22"/><path d="M5 13a7 7 0 0 0 14 0"/></svg>`;
    }

    function generateArtworkSvg(product) {
        const cat = normalizeCategory(product.category);
        const theme = CATEGORY_THEME[cat] || CATEGORY_THEME.bestelakoak;
        const label = escapeHtml(t("cat." + cat).toUpperCase());
        const code = escapeHtml(product.id || "BERMEO");

        let centerGlyph = "";
        if (theme.icon === "book") {
            centerGlyph = `<rect x="112" y="56" width="96" height="114" rx="10" fill="rgba(255,255,255,0.16)" stroke="rgba(255,255,255,0.55)" stroke-width="3"/>
                           <line x1="132" y1="56" x2="132" y2="170" stroke="rgba(255,255,255,0.45)" stroke-width="3"/>
                           <rect x="146" y="84" width="44" height="8" rx="4" fill="${theme.accent}"/>
                           <rect x="146" y="102" width="34" height="6" rx="3" fill="rgba(255,255,255,0.7)"/>`;
        } else if (theme.icon === "disc") {
            centerGlyph = `<circle cx="160" cy="112" r="52" fill="rgba(255,255,255,0.16)" stroke="rgba(255,255,255,0.6)" stroke-width="3"/>
                           <circle cx="160" cy="112" r="24" fill="none" stroke="${theme.accent}" stroke-width="4" stroke-dasharray="18 10"/>
                           <circle cx="160" cy="112" r="10" fill="#ffffff"/>`;
        } else if (theme.icon === "fish") {
            centerGlyph = `<path d="M96 112c22-28 60-34 94-12l24-18v60l-24-18c-34 22-72 16-94-12z" fill="rgba(255,255,255,0.18)" stroke="rgba(255,255,255,0.65)" stroke-width="3"/>
                           <circle cx="126" cy="106" r="5" fill="${theme.accent}"/>`;
        } else if (theme.icon === "shirt") {
            centerGlyph = `<path d="M126 62l16 10c10 6 26 6 36 0l16-10 26 20-12 24-16-8v74h-64V98l-16 8-12-24z" fill="rgba(255,255,255,0.18)" stroke="rgba(255,255,255,0.65)" stroke-width="3"/>`;
        } else if (theme.icon === "ticket") {
            centerGlyph = `<rect x="88" y="78" width="144" height="68" rx="12" fill="rgba(255,255,255,0.16)" stroke="rgba(255,255,255,0.65)" stroke-width="3"/>
                           <line x1="186" y1="82" x2="186" y2="142" stroke="${theme.accent}" stroke-width="3" stroke-dasharray="6 5"/>
                           <rect x="106" y="100" width="60" height="8" rx="4" fill="#ffffff"/>
                           <rect x="106" y="116" width="42" height="6" rx="3" fill="${theme.accent}"/>`;
        } else {
            centerGlyph = `<circle cx="160" cy="80" r="11" fill="none" stroke="${theme.accent}" stroke-width="4"/>
                           <line x1="160" y1="91" x2="160" y2="162" stroke="#ffffff" stroke-width="4" stroke-linecap="round"/>
                           <path d="M122 132c0 22 18 34 38 34s38-12 38-34" fill="none" stroke="#ffffff" stroke-width="4" stroke-linecap="round"/>`;
        }

        return `<svg viewBox="0 0 320 240" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="${code}">
            <defs>
                <linearGradient id="g-${cat}" x1="0" y1="0" x2="1" y2="1">
                    <stop offset="0%" stop-color="${theme.c1}"/>
                    <stop offset="100%" stop-color="${theme.c2}"/>
                </linearGradient>
            </defs>
            <rect width="320" height="240" fill="url(#g-${cat})"/>
            <path d="M0 198 Q80 176 160 198 T320 198 L320 240 L0 240 Z" fill="rgba(255,255,255,0.09)"/>
            <path d="M0 214 Q95 196 190 214 T320 214 L320 240 L0 240 Z" fill="rgba(255,255,255,0.12)"/>
            ${centerGlyph}
            <text x="160" y="218" text-anchor="middle" fill="rgba(255,255,255,0.82)" font-family="system-ui,sans-serif" font-size="11" font-weight="800" letter-spacing="2">${label}</text>
        </svg>`;
    }

    function applyTranslations() {
        document.documentElement.lang = currentLang;
        document.querySelectorAll("[data-i18n]").forEach((el) => {
            el.textContent = t(el.dataset.i18n);
        });
        document.querySelectorAll("[data-i18n-ph]").forEach((el) => {
            el.placeholder = t(el.dataset.i18nPh);
        });
        document.querySelectorAll(".lang-btn").forEach((btn) => {
            btn.classList.toggle("active", btn.dataset.lang === currentLang);
        });
        renderSyncState();
        renderCategoryPills();
        renderProducts();
    }

    function renderSyncState() {
        syncStatusEl.classList.toggle("offline", dbOffline);
        syncTextEl.textContent = t(dbOffline ? "status.offline" : "status.live");
    }

    function renderCategoryPills() {
        const counts = { all: allProducts.length };
        CATEGORY_ORDER.slice(1).forEach((c) => { counts[c] = 0; });
        allProducts.forEach((p) => {
            const cat = normalizeCategory(p.category);
            counts[cat] = (counts[cat] || 0) + 1;
        });

        const html = CATEGORY_ORDER
            .filter((cat) => cat === "all" || counts[cat] > 0)
            .map((cat) => {
                const active = activeCategory === cat ? "active" : "";
                const icon = cat === "all" ? "" : categoryIconSvg(cat);
                return `<button type="button" class="cat-pill ${active}" data-cat="${cat}" role="tab" aria-selected="${activeCategory === cat}">
                    ${icon}
                    <span>${escapeHtml(t("cat." + cat))}</span>
                    <span class="cat-count">${counts[cat]}</span>
                </button>`;
            })
            .join("");

        categoryPillsEl.innerHTML = html;
        categoryPillsEl.querySelectorAll(".cat-pill").forEach((btn) => {
            btn.addEventListener("click", () => {
                activeCategory = btn.dataset.cat;
                renderCategoryPills();
                renderProducts();
            });
        });
    }

    function getFilteredProducts() {
        const query = searchInput.value.trim().toLowerCase();
        const onlyAvail = onlyAvailableChk.checked;
        const sort = sortSelect.value;

        const filtered = allProducts.filter((p) => {
            const cat = normalizeCategory(p.category);
            if (activeCategory !== "all" && cat !== activeCategory) {
                return false;
            }
            if (onlyAvail && Number(p.stock || 0) <= 0) {
                return false;
            }
            if (query) {
                const haystack = `${p.id} ${p.name} ${p.description} ${t("cat." + cat)}`.toLowerCase();
                if (!haystack.includes(query)) {
                    return false;
                }
            }
            return true;
        });

        filtered.sort((a, b) => {
            if (sort === "price-asc") return Number(a.price) - Number(b.price);
            if (sort === "price-desc") return Number(b.price) - Number(a.price);
            if (sort === "stock-desc") return Number(b.stock) - Number(a.stock);
            return String(a.name || "").localeCompare(String(b.name || ""), currentLang);
        });

        return filtered;
    }

    function stockBadgeInfo(p) {
        const stock = Number(p.stock || 0);
        const min = Number(p.stockMin || 0);
        if (stock <= 0) {
            return { cls: "stock-out", label: t("stock.out") };
        }
        if (stock <= min) {
            return { cls: "stock-low", label: t("stock.low") };
        }
        return { cls: "stock-ok", label: t("stock.ok") };
    }

    function updateHeroStats() {
        const cats = new Set(allProducts.map((p) => normalizeCategory(p.category)));
        const availableCount = allProducts.filter((p) => Number(p.stock || 0) > 0).length;
        document.getElementById("stat-total").textContent = String(allProducts.length);
        document.getElementById("stat-categories").textContent = String(cats.size);
        document.getElementById("stat-available").textContent = String(availableCount);
    }

    function buildMediaMarkup(p, highRes) {
        const art = `<div class="card-art">${generateArtworkSvg(p)}</div>`;
        if (p.hasImage && p.imageUrl) {
            const src = `${escapeHtml(p.imageUrl)}?v=${cacheBust}`;
            return `${art}<img src="${src}" alt="${escapeHtml(p.name)}" loading="${highRes ? "eager" : "lazy"}" onerror="this.remove()">`;
        }
        return art;
    }

    function renderProducts() {
        clearSearchBtn.classList.toggle("hidden", !searchInput.value);
        updateHeroStats();

        if (dbOffline) {
            productGridEl.classList.add("hidden");
            emptyStateEl.classList.remove("hidden");
            document.getElementById("state-icon").textContent = "⚓";
            document.getElementById("state-title").textContent = t("offline.title");
            document.getElementById("state-desc").textContent = t("offline.desc");
            resultsSummaryEl.textContent = "";
            return;
        }

        const list = getFilteredProducts();
        resultsSummaryEl.textContent = t("results.summary")
            .replace("{shown}", String(list.length))
            .replace("{total}", String(allProducts.length));

        if (list.length === 0) {
            productGridEl.classList.add("hidden");
            emptyStateEl.classList.remove("hidden");
            document.getElementById("state-icon").textContent = "🔍";
            document.getElementById("state-title").textContent = t("empty.title");
            document.getElementById("state-desc").textContent = t("empty.desc");
            return;
        }

        emptyStateEl.classList.add("hidden");
        productGridEl.classList.remove("hidden");

        productGridEl.innerHTML = list.map((p) => {
            const cat = normalizeCategory(p.category);
            const sb = stockBadgeInfo(p);
            const desc = p.description && p.description.trim() ? p.description : t("no.description");
            const reservedHtml = Number(p.reserved || 0) > 0
                ? `<span class="card-reserved-pill">${escapeHtml(t("reserved.badge").replace("{n}", String(p.reserved)))}</span>`
                : "";
            const units = t("units.label").replace("{n}", String(p.stock));

            return `<article class="product-card" tabindex="0" data-id="${escapeHtml(p.id)}">
                <div class="card-media">
                    ${buildMediaMarkup(p, false)}
                    <div class="card-top-badges">
                        <span class="badge badge-category">${escapeHtml(t("cat." + cat))}</span>
                        <span class="stock-badge ${sb.cls}">${escapeHtml(sb.label)}</span>
                    </div>
                    ${reservedHtml}
                </div>
                <div class="card-body">
                    <span class="card-code">${escapeHtml(p.id)}</span>
                    <h3 class="card-title">${escapeHtml(p.name)}</h3>
                    <p class="card-desc">${escapeHtml(desc)}</p>
                    <div class="card-footer">
                        <span class="card-price">${escapeHtml(formatPrice(p.price))}</span>
                        <span class="card-units">${escapeHtml(units)}</span>
                    </div>
                </div>
            </article>`;
        }).join("");

        productGridEl.querySelectorAll(".product-card").forEach((card) => {
            const open = () => {
                const found = allProducts.find((item) => item.id === card.dataset.id);
                if (found) openModal(found);
            };
            card.addEventListener("click", open);
            card.addEventListener("keydown", (e) => {
                if (e.key === "Enter" || e.key === " ") {
                    e.preventDefault();
                    open();
                }
            });
        });
    }

    function openModal(p) {
        const cat = normalizeCategory(p.category);
        const sb = stockBadgeInfo(p);
        document.getElementById("modal-media").innerHTML = buildMediaMarkup(p, true);
        document.getElementById("modal-category").textContent = t("cat." + cat);
        document.getElementById("modal-id").textContent = p.id;
        document.getElementById("modal-title").textContent = p.name;
        document.getElementById("modal-price").textContent = formatPrice(p.price);

        const stockBadge = document.getElementById("modal-stock-badge");
        stockBadge.className = `stock-badge ${sb.cls}`;
        stockBadge.textContent = sb.label;

        document.getElementById("modal-description").textContent =
            p.description && p.description.trim() ? p.description : t("no.description");
        document.getElementById("modal-stock-total").textContent = String(p.stock);
        document.getElementById("modal-stock-reserved").textContent = String(p.reserved || 0);
        document.getElementById("modal-stock-available").textContent = String(p.available ?? p.stock);

        modalEl.classList.remove("hidden");
        document.body.style.overflow = "hidden";
    }

    function closeModal() {
        modalEl.classList.add("hidden");
        document.body.style.overflow = "";
    }

    async function loadCatalog() {
        refreshBtn.classList.add("spinning");
        if (allProducts.length === 0) {
            loadingGridEl.classList.remove("hidden");
            productGridEl.classList.add("hidden");
            emptyStateEl.classList.add("hidden");
        }

        try {
            const resp = await fetch("/api/productos", { cache: "no-store" });
            if (!resp.ok) {
                throw new Error("HTTP " + resp.status);
            }
            const data = await resp.json();
            allProducts = Array.isArray(data.products) ? data.products : [];
            dbOffline = false;
            cacheBust = Date.now();

            const now = new Date();
            footerUpdatedEl.textContent = t("footer.updated") + now.toLocaleTimeString(currentLang === "es" ? "es-ES" : "eu-ES");
        } catch (err) {
            dbOffline = true;
            allProducts = [];
        } finally {
            loadingGridEl.classList.add("hidden");
            refreshBtn.classList.remove("spinning");
            renderSyncState();
            renderCategoryPills();
            renderProducts();
        }
    }

    document.querySelectorAll(".lang-btn").forEach((btn) => {
        btn.addEventListener("click", () => {
            currentLang = btn.dataset.lang;
            localStorage.setItem("bermeo_web_lang", currentLang);
            applyTranslations();
        });
    });

    searchInput.addEventListener("input", renderProducts);
    clearSearchBtn.addEventListener("click", () => {
        searchInput.value = "";
        searchInput.focus();
        renderProducts();
    });
    onlyAvailableChk.addEventListener("change", renderProducts);
    sortSelect.addEventListener("change", renderProducts);
    refreshBtn.addEventListener("click", loadCatalog);
    resetBtn.addEventListener("click", () => {
        if (dbOffline) {
            loadCatalog();
            return;
        }
        searchInput.value = "";
        activeCategory = "all";
        onlyAvailableChk.checked = false;
        renderCategoryPills();
        renderProducts();
    });

    modalCloseBtn.addEventListener("click", closeModal);
    modalEl.addEventListener("click", (e) => {
        if (e.target === modalEl) closeModal();
    });
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape" && !modalEl.classList.contains("hidden")) {
            closeModal();
        }
    });

    applyTranslations();
    loadCatalog();
})();
