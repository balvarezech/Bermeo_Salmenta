# Bermeo Salmenta v2.0.0 — Egindako Hobekuntzak / Mejoras Realizadas

Dokumentu honek **Bermeo Salmenta** aplikazioan (PDFko **SALMENTAK** ataleko eskakizunetan oinarrituta eta ikuspegi bisual, funtzional zein hedapen-mailako hobekuntzekin) egindako aldaketa guztiak jasotzen ditu, bai **euskaraz** bai **gaztelaniaz**.

> [Euskara](#euskara) · [Castellano](#castellano)

---

<a id="euskara"></a>
## Euskara

### 1. PDFko SALMENTAK ataleko eskakizunak

1. **Data aldatzeko aukera kendu**
   - **Salmenta Berria** (`SalmentaBerriaPanela`) eta **Stock Mugimendu Berria** (`MugimenduBerriaPanela`) paneletan egutegiko hautatzailea (`...`) kendu da.
   - Data eremua irakurtzeko soilik (`editable = false`) utzi da eta beti sistemaren uneko data (`LocalDate.now()`) ezartzen da automatikoki, bai pantailan bai kontroladorean (`Kontroladorea`) eta XML inportazioan.
   - Data-hautatzaileak (`DataAukeratzailea`, hilabete izenak euskaratuta) kontsulta- eta txosten-iragazkietan bakarrik mantendu dira (`MugimenduakIkusiPanela` eta `InprimatuPanela`).

2. **ID-a garatu eta pertsonalizatu (aurrizkiekin eta erabiltzaileak sortzeko moduan)**
   - Datu-basean `produktua.idProduktua` zutabea `INT AUTO_INCREMENT`-etik `VARCHAR(30) PRIMARY KEY`-ra aldatu da, eta kanpo-gakoetan (`saldu_da`, `kudeatzen_du_produktua`, `stockmugimendua`) `ON UPDATE CASCADE` gehitu da, lehendik dauden IDak ere aldatu ahal izateko.
   - `produktua.mota` `VARCHAR(50)` bihurtu da kategoria berriak onartzeko: **Liburua (`LI`)**, **CD (`CD`)**, **Sarrera (`SA`)**, **Kontserba (`KO`)**, **Arropa (`AR`)**, **Ticket (`TI`)** eta **Bestelakoak (`BE` edo izenaren lehen bi letrak)**.
   - **Artikulu Berria** (`ArtikuluBerriaPanela`) formularioan erabiltzaileak edozein ID alfanumeriko idatz dezake (`^[A-Za-z0-9_-]{2,30}$`), eta **`Sortu ID`** botoiak hurrengo ID librea proposatzen du automatikoki (`LI-001`, `CD-001`, `SA-001`...).
   - **Artikuluen Aldaketa** (`ArtikuluaAldatuPanela`) panelean artikulu baten IDa zuzenean editatzeko aukera ere gehitu da.

3. **Stock mugimendu berriak izenaren edo aurkibidearen bidez egitea**
   - `MugimenduBerriaPanela`-ko ID testu-kutxa soilaren ordez:
     - Denbora errealeko bilatzailea gehitu da **izenaren, IDaren edo deskribapenaren** bidez iragazteko.
     - Produktu-hautatzailea (`JComboBox<ProduktuAukera>`) gehitu da, marratxodun IDak (`LI-001`, `CD-001`...) akatsik gabe kudeatzeko.
     - **`Aurkibidea...`** botoia sartu da: artikulu guztien taula bilagarri bat irekitzen du eta klik bikoitzarekin aukeratzen da.
     - Hautatutako artikuluaren **uneko stock-a eta stock minimoa** erakusten dituen egoera-etiketa gehitu da.

4. **Stock-a minusen (negatiboan) jartzea eragotzi**
   - **Datu-base mailan**: `CHECK (stock >= 0)`, `CHECK (prezioa >= 0)`, `CHECK (stock_minimoa >= 0)` eta `CHECK (kantitatea > 0)` murrizketak gehitu dira.
   - **DAO mailan (transakzio atomikoak)**: `StockMugimenduaDAO` eta `SalmentaDAO` (`erregistratuSalmentaOsoa`) klaseek errenkada blokeatzen dute (`SELECT ... FOR UPDATE`), orgako lerro errepikatuak bateratzen dituzte, `UPDATE produktua SET stock = stock - ? WHERE idProduktua = ? AND stock >= ?` egiaztatzen dute eta stock nahikorik ez badago `rollback()` osoa egiten dute.
   - **Interfaze mailan**: orgara produktu bat gehitzean lehendik organ dagoen kantitatea ere kontuan hartzen da, `JSpinner` bidez kantitate positiboak bakarrik onartzen dira, eta stock-a `0` denean saltzea blokeatzen da.

5. **Excel (`.xlsx`) esportazioa eta `ID Salmenta` + artikuluaren deskribapena txostenetan**
   - `TxostenEsportatzailea` utilitatea sortu da **Apache POI** (`.xlsx` formatu profesionalarekin: izenburua, goiburu urdin ilunak, zebra errenkadak, diru-formatua, autofiltroa, panel izoztua eta guztirako batuketa) eta **OpenPDF** (`.pdf` zuzenean fitxategira gordetzeko) erabiliz.
   - `ProduktuaDAO.lortuSalmentakTxostena` kontsulta `saldu_da` eta `produktua` taulekin elkartu da (`JOIN`), txostenean eremu hauek guztiak ateratzeko:
     `ID Salmenta`, `Data`, `Saltzailea`, `ID Artikulua`, `Artikulua`, `Artikuluaren Deskribapena`, `Kantitatea`, `Prezioa (€)`, `Subtotala (€)` eta `Salmenta Totala (€)`.
   - `StockMugimenduaDAO` kontsultetan ere `ID Artikulua` eta `Deskribapena` gehitu dira.
   - Excel esportazio botoiak gehitu dira **Txostenak** (`InprimatuPanela`), **Artikuluak Bilatu** (`ArtikuluaBilatuPanela`) eta **Stock Mugimenduak** (`MugimenduakIkusiPanela`) paneletan.

---

### 2. Hobekuntza bisualak, funtzionalak eta akats-zuzenketa

- **Itxura modernoa (`FlatLaf` + `UiTema`)**: `FlatLightLaf` gaia ezarri da ertza biribilduak eta kontraste argia emateko; taula guztietan goiburu urdin ilunak testu zuriarekin, zebra-lerroak, zutabeka ordenatzea eta stock-aren kolore-semaforoa (`0` gorria, `<= minimoa` laranja, normala berdea).
- **Hasierako pantaila KPI txartelekin**: `AdminIkuspegia` eta `SalmentaIkuspegia` paneletan 4 txartel dinamiko gehitu dira (*Salmentak Guztira*, *Gaurko Salmentak*, *Artikuluak Kop.*, *Stock Abisuak*), eta ezkerreko menuan saioa hasitako erabiltzailearen benetako izena eta iniziala agertzen dira.
- **Salmenta kutxa (TPV) erosoagoa**: artikulu-bilatzaile azkarra, **`Kendu lerroa`** eta **`Garbitu orga`** botoiak gehitu dira `SalmentaBerriaPanela`-n.
- **Zuzendutako akatsak**:
  - `kudeatzailea` rola `ErabiltzaileaDAO.saioaHasi` metodoan onartuta eta `rol_saltzaile`-rako SQL baimenak osatuta.
  - `StockMugimenduaDAO`-n `"Sarrera"` / `"Irteera"` iragazkiak `"sartu"` / `"irten"` balioetara egoki itzulita.
  - `InprimatuPanela`-ko artikulu eta kudeatzaile desplegableak behar bezala kargatuta panela irekitzean.
  - Taula-errenkadak ordenatzean `convertRowIndexToModel` aplikatuta hautatutako lerro okerra ez hartzeko.
  - Logoa classpath-etik (`/img/bermeo_logo.jpg`) kargatuta JAR barrutik ere ondo ikusteko.
  - Saio-hasieran `Enter` teklarekin sartzea eta **"Datu-basearen ezarpenak"** leihoa gehituta (`Konexioa` klaseak `config.properties` eta ingurune-aldagaiak onartzen ditu).
- **Python Dashboard-a (`Digitalizazioa/dashboard/app.py`)**: salmenten xehetasunen taula berria (`ID Salmenta`, `ID Artikulua`, `Artikuluaren Deskribapena`...) eta Excel (`.xlsx`) deskarga botoia gehitu dira.

---

### 3. Hedapena (Despliegue) eta probak

- **Maven eta Fat JAR (`pom.xml`)**: proiektua Maven egitura estandarrera eraman da eta `maven-shade-plugin` bidez exekutagarri bakarra sortzen da (`dist/bermeo-salmenta-2.0.0.jar`).
- **Docker Compose eta Migrazioa**: root mailako `docker-compose.yml` eta `.env.example` sortu dira, `Digitalizazioa/docker-compose.yml` MySQL `healthcheck`-arekin hobetu da, eta `Datu_Baseak/migrazioa_v2.sql` sortu da aurretik zeuden datu-baseak eguneratzeko.
- **Eraikitze- eta abiarazte-scriptak**: `build.bat`, `build.sh`, `run.bat`, `run.sh`, `DEPLOY.md` eta `readme.md` gehitu dira.
- **Test automatizatuak**: 14 JUnit 5 test (`ErabiltzaileaDAOTest`, `ProduktuaDAOTest`, `SalmentaEtaStockTest`, `TxostenEsportatzaileaTest`) H2 datu-base isolatuarekin (MySQL moduan) exekutatu eta gainditu dira (`14/14` ondo).

---
---

<a id="castellano"></a>
## Castellano

### 1. Requisitos del apartado SALMENTAK del PDF

1. **Quitar la opción de cambiar la fecha (*"Data aldatzeko aukera kendu"*)**
   - En **Salmenta Berria** (`SalmentaBerriaPanela`) y **Stock Mugimendu Berria** (`MugimenduBerriaPanela`) se ha eliminado el selector de calendario (`...`).
   - El campo de fecha queda bloqueado como solo lectura y asigna siempre la fecha actual del sistema (`LocalDate.now()`), tanto en la interfaz como en `Kontroladorea` y al importar XML.
   - Los selectores de fecha (`DataAukeratzailea`, con nombres de meses en euskera) se conservan únicamente en los filtros de búsqueda e informes (`MugimenduakIkusiPanela` e `InprimatuPanela`).

2. **Desarrollar IDs personalizables con prefijos (*"ID-a GARATU: li liburuak, Cd cdak, sa sarrerak..."*)**
   - En base de datos se ha migrado `produktua.idProduktua` de `INT AUTO_INCREMENT` a `VARCHAR(30) PRIMARY KEY`, añadiendo `ON UPDATE CASCADE` en las claves foráneas (`saldu_da`, `kudeatzen_du_produktua`, `stockmugimendua`) para permitir incluso renombrar IDs existentes.
   - Se ha ampliado `produktua.mota` a `VARCHAR(50)` para soportar nuevas categorías: **Liburua (`LI`)**, **CD (`CD`)**, **Sarrera (`SA`)**, **Kontserba (`KO`)**, **Arropa (`AR`)**, **Ticket (`TI`)** y **Bestelakoak (`BE` o las 2 primeras letras del nombre)**.
   - En **Artikulu Berria** (`ArtikuluBerriaPanela`) el usuario puede escribir cualquier ID alfanumérico (`^[A-Za-z0-9_-]{2,30}$`) o pulsar **`Sortu ID`** para autogenerar la siguiente sugerencia disponible (`LI-001`, `CD-001`, `SA-001`...).
   - En **Artikuluen Aldaketa** (`ArtikuluaAldatuPanela`) también se ha habilitado la edición del ID del artículo.

3. **Facilitar nuevos movimientos de stock por nombre o índice (*"Izena jartzeko aukera / aurkibide bat sartu"*)**
   - En `MugimenduBerriaPanela` se ha sustituido la caja de texto plano del ID por:
     - Un buscador en tiempo real que filtra por **nombre, ID o descripción**.
     - Un desplegable tipado (`JComboBox<ProduktuAukera>`) que evita errores al trabajar con IDs que contienen guiones (`LI-001`, `CD-001`...).
     - El botón **`Aurkibidea...`**, que abre una ventana modal con tabla buscable de todo el catálogo para seleccionar con doble clic.
     - Un indicador en tiempo real del **stock actual, stock mínimo** y alerta si la salida solicitada supera el stock disponible.

4. **Impedir stock negativo (*"Stock-a minusen jartzen da"*)**
   - **Base de datos**: restricciones `CHECK (stock >= 0)`, `CHECK (prezioa >= 0)`, `CHECK (stock_minimoa >= 0)` y `CHECK (kantitatea > 0)`.
   - **DAOs transaccionales**: `StockMugimenduaDAO` y `SalmentaDAO` (`erregistratuSalmentaOsoa`) bloquean las filas con `SELECT ... FOR UPDATE`, agrupan líneas duplicadas del carrito, validan `UPDATE produktua SET stock = stock - ? WHERE idProduktua = ? AND stock >= ?` y ejecutan `rollback()` completo si falta stock.
   - **Interfaz**: el carrito suma la cantidad ya añadida del mismo artículo antes de validar contra el stock, usa `JSpinner` positivo (`>= 1`) y bloquea ventas de productos con stock `0`.

5. **Exportación a Excel (`.xlsx`) y PDF con `ID Salmenta` y descripción del artículo**
   - Creada la utilidad `TxostenEsportatzailea` con **Apache POI** (hojas `.xlsx` con título corporativo, cabecera azul marino, filas alternas, formato de moneda, autofiltro, fila congelada y total) y **OpenPDF** (generación directa de `.pdf` sin pasar por impresora virtual).
   - Actualizada la consulta `ProduktuaDAO.lortuSalmentakTxostena` haciendo `JOIN` con `saldu_da` y `produktua` para incluir:
     `ID Salmenta`, `Data`, `Saltzailea`, `ID Artikulua`, `Artikulua`, `Artikuluaren Deskribapena`, `Kantitatea`, `Prezioa (€)`, `Subtotala (€)` y `Salmenta Totala (€)`.
   - Enriquecidos también los listados e informes de `StockMugimenduaDAO` con `ID Artikulua` y `Deskribapena`.
   - Añadidos botones de exportación a Excel en **Txostenak** (`InprimatuPanela`), **Artikuluak Bilatu** (`ArtikuluaBilatuPanela`) y **Stock Mugimenduak** (`MugimenduakIkusiPanela`).

---

### 2. Mejoras visuales, funcionales y corrección de errores

- **Interfaz renovada (`FlatLaf` + `UiTema`)**: activado `FlatLightLaf` con bordes redondeados; tablas unificadas con cabecera azul marino y texto blanco legible, filas zebra, ordenación por columnas y semáforo visual de stock (`0` en rojo, `<= mínimo` en ámbar, normal en verde).
- **Dashboard con 4 tarjetas KPI + usuario conectado**: `AdminIkuspegia` y `SalmentaIkuspegia` muestran en tiempo real *Salmentak Guztira*, *Gaurko Salmentak*, *Artikuluak Kop.* y *Stock Abisuak*, además del nombre e inicial del usuario logueado en la barra lateral.
- **TPV mejorado en Salmenta Berria**: buscador rápido de artículos y botones **`Kendu lerroa`** (quitar línea) y **`Garbitu orga`** (vaciar carrito).
- **Corrección de bugs detectados**:
  - Soporte del rol `kudeatzailea` en `ErabiltzaileaDAO.saioaHasi` y permisos completos para `rol_saltzaile` en SQL.
  - Traducción correcta de filtros `"Sarrera"` / `"Irteera"` a `"sartu"` / `"irten"` en `StockMugimenduaDAO`.
  - Carga de desplegables de artículos y gestores al abrir `InprimatuPanela`.
  - Uso de `convertRowIndexToModel` al seleccionar filas en tablas ordenadas.
  - Carga del logo desde classpath (`/img/bermeo_logo.jpg`) para que funcione dentro del JAR empaquetado.
  - Acceso con tecla `Enter` en el login y diálogo **"Datu-basearen ezarpenak"** para probar y guardar la configuración en `config.properties` (soportando además variables de entorno en `Konexioa`).
- **Dashboard Python (`Digitalizazioa/dashboard/app.py`)**: añadida tabla detallada de ventas (`ID Salmenta`, `ID Artikulua`, `Artikuluaren Deskribapena`...) y botón de descarga directa en Excel (`.xlsx`).

---

### 3. Preparación para despliegue y verificación

- **Maven y Fat JAR (`pom.xml`)**: proyecto reestructurado al estándar Maven y empaquetado con `maven-shade-plugin` en un único ejecutable autocontenido (`dist/bermeo-salmenta-2.0.0.jar`).
- **Docker Compose y migración SQL**: añadidos `docker-compose.yml` y `.env.example` en la raíz, `healthcheck` de MySQL en `Digitalizazioa/docker-compose.yml`, y script `Datu_Baseak/migrazioa_v2.sql` para actualizar bases de datos existentes.
- **Scripts y guías**: creados `build.bat`, `build.sh`, `run.bat`, `run.sh`, `DEPLOY.md` y actualizado `readme.md`.
- **Pruebas automatizadas**: 14 tests JUnit 5 (`ErabiltzaileaDAOTest`, `ProduktuaDAOTest`, `SalmentaEtaStockTest`, `TxostenEsportatzaileaTest`) ejecutados contra una BD H2 aislada en modo MySQL (`14/14` superados sin errores ni fallos).
