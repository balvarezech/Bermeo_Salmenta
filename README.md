# Bermeo Salmenta v2.0.0

**Bermeoko Udalaren Salmenta eta Stock Kudeaketa Aplikazioa** *(Aplicación de Gestión de Ventas y Stock del Ayuntamiento de Bermeo)*.

Dokumentazio osoa eta xehetua PDF gidan duzu (Euskaraz eta Gaztelaniaz):
👉 **[Guia_Despliegue_Hedapen_Gida.pdf](Guia_Despliegue_Hedapen_Gida.pdf)**

---

## Egitura Garbia / Estructura Limpia

```text
├── app/                     # Java 17 + Maven + Swing/FlatLaf mahaigaineko aplikazioa
├── db/
│   ├── 01_schema.sql        # Datu-basearen eskema (taulak, triggerrak, prozedurak, rolak)
│   ├── 02_seed_data.sql     # Hasierako datuak (erabiltzaileak, produktuak, adibideak)
│   ├── init_all.sql         # Guztia fitxategi bakarrean (XAMPP / MySQL lokaletarako)
│   └── migrations/          # Datu-base zaharrak eguneratzeko migrazio scriptak
├── docker-compose.yml       # MySQL 8.0 edukiontzia abiarazteko konfigurazioa
├── .env.example             # Ingurune-aldagaien txantiloia (aukerakoa)
├── config.properties.example# Aplikazioaren konfigurazio-txantiloia
├── deploy.bat / deploy.sh   # 1 klik: konpilatu + testak + JAR + MySQL (Docker)
├── start.bat / start.sh     # Aplikazioa abiarazi (behar bada MySQL ere pizten du)
├── stop.bat / stop.sh       # MySQL edukiontzia gelditu (datuak galdu gabe)
└── Guia_Despliegue_Hedapen_Gida.pdf  # Hedapen Gida PDFa (Euskara & Castellano)
```

---

## Hasiera Azkarra / Inicio Rápido

### Windows (1 klik)
1. **Lehen aldian (hedapena):** exekutatu `deploy.bat` *(Java 17+ eta Maven 3.8+; Docker Desktop baduzu MySQL automatikoki abiarazten du)*.
2. **Aplikazioa irekitzeko:** klik bikoitza `start.bat` fitxategian.
3. **Gelditzeko (Docker):** exekutatu `stop.bat`.

### Linux / macOS
```bash
chmod +x deploy.sh start.sh stop.sh
./deploy.sh
./start.sh
```

> **Docker gabe (XAMPP / MySQL lokala):** inportatu `db/init_all.sql` MySQL edo phpMyAdmin-en (edo exekutatu `mysql -u root -p < db/init_all.sql`) eta ireki `start.bat`. Behar izanez gero, egokitu kredentzialak Login pantailako **"DB ezarpenak / Config. BD"** botoitik.

---

## Hasierako Erabiltzaileak / Usuarios Iniciales

| Erabiltzailea / Usuario | Pasahitza / Contraseña | Rola / Rol |
|---|---|---|
| `jartetxe` | `1234` | `administraria` (Administratzailea / Administrador) |
| `amendi` | `abcd` | `kudeatzailea` (Kudeatzailea / Gestor) |
| `mgoiko` | `5678` | `salmenta_erabiltzailea` (TPV / Saltzailea) |
