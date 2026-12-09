# Lumen — Estudio Fotográfico

<p align="center">
  <img src="docs/long.png" alt="Lumen - Examen Transversal 3" width="900">
</p>

## Examen Transversal N° 3

Lo que deben de hacer es **clonar el repositorio junto con las credenciales de la
base de datos** (`credential.env` — *completamente anti hackeos*) y **ejecutar el
proyecto en IntelliJ**.

### Pasos

1. **Clonar el repo** (las credenciales vienen incluidas, no las borren):

   ```bash
   git clone https://github.com/estebanlol/Lumen.git
   cd Lumen
   ```

2. **Abrirlo en IntelliJ IDEA**
   - *File → Open* → seleccionar la carpeta del proyecto.
   - Dejar que sincronice Maven (usar el wrapper `mvnw`, no hace falta instalar Maven).

3. **Base de datos MySQL**
   - El archivo `credential.env` en la raíz trae `DB_URL`, `DB_USER` y `DB_PASSWORD`.
   - `ConexionDB` lo lee solo: si quieres usar otra BD, edita ese archivo (o pásalo con
     `-Denv.file=otro.env`). **No suban contrasenas nuevas al repo.**

4. **Ejecutar**
   - Clase principal: `com.example.lumen.HelloApplication` (o `Launcher`).
   - O desde la terminal: `./mvnw clean javafx:run`

### Requisitos

- JDK 21+ (compilador configurado a 27)
- IntelliJ IDEA
- MySQL 8
- JavaFX 21 (lo baja Maven solo)

---

<p align="center">
  <img src="docs/bsite.png" alt="Lumen - Site B" width="900">
</p>

<p align="center">💻 Lumen · JavaFX + MySQL · hecho para el examen transversal N° 3</p>
