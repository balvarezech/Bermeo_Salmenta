# Bermeoko Udala - Salmentak eta Stock Kudeaketa (v2.0.0)

Sistema osoa artikuluen, stock mugimenduen eta salmenten kudeaketarako:
- **Mahaigaineko Aplikazioa (Java Swing + Maven)**: `Programazioa/Bermeo_Salmenta/Erronka`
- **Datu-basea (MySQL 8.0)**: `Datu_Baseak/`
- **Webgunea eta Aginte-koadroa (Docker + Nginx + Streamlit)**: `Digitalizazioa/` eta `Marka_Lengoaiak/`

## Hasiera Azkarra (Despliegue)

1. **Zerbitzuak abiarazi (MySQL + Web + Dashboard)**:
   ```bash
   docker compose up -d --build
   ```
2. **Mahaigaineko aplikazioa konpilatu eta abiarazi**:
   - Windows: `build.bat` eta `run.bat`
   - Linux/Mac: `./build.sh` eta `./run.sh`

Ikusi argibide zehatzak [DEPLOY.md](DEPLOY.md) fitxategian.
