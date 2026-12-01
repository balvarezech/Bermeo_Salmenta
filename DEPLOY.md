# Guía de Despliegue - Bermeo Salmenta v2.0.0

Este documento detalla cómo desplegar todo el ecosistema **Bermeo Salmenta**:
1. **Infraestructura Docker**: Base de datos MySQL 8.0 + Web pública Nginx + Dashboard analítico Streamlit.
2. **Aplicación de Escritorio Java Swing** (`bermeo-salmenta-2.0.0.jar`).

---

## 1. Despliegue de Base de Datos, Web y Dashboard (Docker Compose)

Desde la raíz del repositorio:

1. *(Opcional)* Copia `.env.example` a `.env` si quieres personalizar contraseñas o puertos:
   ```bash
   cp .env.example .env
   ```
   Por defecto:
   - **MySQL 8.0**: puerto `3306` (`salmentak_bermeo`, usuario `root`, contraseña `rootpassword`)
   - **Web Nginx**: `http://localhost:8080`
   - **Dashboard Streamlit**: `http://localhost:8501`

2. Levanta los servicios:
   ```bash
   docker compose up -d --build
   ```
   > **Nota:** MySQL ejecutará automáticamente `Datu_Baseak/Datu_Basearen_sorrera` y `Datu_Baseak/Datu_Baserako_datuak` la primera vez que se inicializa el volumen `db_data`.
   > Si ya tenías una BD anterior con datos antiguos, ejecuta `Datu_Baseak/migrazioa_v2.sql` o recrea el volumen (`docker compose down -v && docker compose up -d --build`).

---

## 2. Compilación y Ejecución de la Aplicación de Escritorio (Java)

### Requisitos
- **Java 17 o superior** (para ejecutar y compilar).
- **Maven 3.8+** (solo si deseas recompilar desde el código fuente).

### Compilar y empaquetar (Fat JAR)
- **Windows:**
  ```bat
  build.bat
  ```
- **Linux / macOS:**
  ```bash
  chmod +x build.sh run.sh
  ./build.sh
  ```

Esto ejecuta los tests automatizados y genera el ejecutable autocontenido en `dist/bermeo-salmenta-2.0.0.jar` junto a `dist/config.properties.example`.

### Ejecutar la aplicación
- **Windows:** doble clic o ejecutar `run.bat`
- **Linux / macOS:** `./run.sh`
- O manualmente:
  ```bash
  java -jar dist/bermeo-salmenta-2.0.0.jar
  ```

### Configurar la conexión a la Base de Datos
La aplicación busca la configuración en este orden:
1. Variables de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).
2. Archivo `config.properties` en el mismo directorio desde el que se ejecuta el JAR.
3. Valores por defecto (`localhost:3306/salmentak_bermeo`, `root` / `rootpassword`).

Además, en la pantalla de inicio de sesión hay un botón **"Datu-basearen ezarpenak"** que permite probar y guardar la conexión directamente en `config.properties` sin tocar código.

---

## 3. Usuarios de Prueba Iniciales

| Usuario | Contraseña | Rol |
|---|---|---|
| `jartetxe` | `1234` | `administraria` (Acceso completo) |
| `amendi` | `abcd` | `kudeatzailea` (Gestión) |
| `mgoiko` | `5678` | `salmenta_erabiltzailea` (TPV / Ventas) |

---

## 4. Resumen de Cambios Aplicados (Apartado SALMENTAK del PDF)

1. **Fecha fija en ventas y movimientos nuevos**: eliminada la opción de cambiar fecha; se asigna automáticamente la fecha actual del sistema (`YYYY-MM-DD`).
2. **IDs de artículos personalizables con prefijos**: migración a `VARCHAR(30)` en BD y aplicación. El usuario puede escribir cualquier ID o autogenerar sugerencias por categoría (`LI-001` libros, `CD-001` CDs, `SA-001` entradas, `KO-001` conservas, `AR-001` ropa, etc.).
3. **Búsqueda por nombre e índice en Movimientos de Stock**: selector filtrable por nombre/ID/descripción + modal "Aurkibidea..." + indicador de stock actual y mínimo.
4. **Protección contra stock negativo**: bloqueo en formulario/carrito, validación transaccional `FOR UPDATE` en DAOs y `CHECK (stock >= 0)` en MySQL.
5. **Exportación Excel (.xlsx) e informes enriquecidos**: exportación a Excel y PDF real en todos los listados e informes, incluyendo `ID Salmenta` y `Artikuluaren Deskribapena` en el informe de ventas y en el de movimientos.
