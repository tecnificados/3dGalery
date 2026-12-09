# Galería 3D

Una sala con seis cuadros geométricos, creada con Java y jMonkeyEngine.

## Ejecutar

Con JDK 21 o superior y Maven, abre una terminal en esta carpeta y ejecuta:

```powershell
mvn compile exec:exec
```

Maven descarga las dependencias en la primera ejecución.

- **WASD** o **flechas** para caminar.
- **Ratón** para mirar a tu alrededor.
- **Alt+Enter** para alternar entre pantalla completa y modo ventana.
- **R** para girar 180 grados.
- **F2** para alternar entre castellano e inglés.
- **Esc** para cerrar la galería.

La galería arranca en pantalla completa y en castellano. Puedes acercarte a los cuadros para ver la obra y leer su cartela. Las paredes limitan el recorrido.


## Textos de la galería

Las traducciones están en `src/main/resources/galeria/textos.properties` (castellano) y `src/main/resources/galeria/textos_en.properties` (inglés). Ambos archivos usan las mismas claves.

## Versión para navegador

La compilación web usa el [port comunitario NGE](https://ngengine.org/docs/build/#building-for-the-web-browser) de jMonkeyEngine, con TeaVM y WebGL2. Comparte con la aplicación de escritorio la escena Java, el movimiento y las traducciones.

Desde la raíz del proyecto, con **JDK 21** y **Python 3**, ejecuta en PowerShell:

    .\web\gradlew.bat -p web buildWeb
    python -m http.server 8000 --bind 127.0.0.1 --directory web/build/site

Abre [http://localhost:8000](http://localhost:8000) en un navegador con WebGL2. En Linux o macOS, usa `sh web/gradlew -p web buildWeb` y `python3` para el servidor.

- **Clic en la sala** para que el ratón controle la vista. **Esc** libera el ratón.
- **WASD** o **flechas** para caminar.
- **R** para girar 180 grados.
- **F2** alterna entre castellano e inglés.
- El botón **Pantalla completa** activa o desactiva este modo cuando el navegador lo admite.

El resultado en `web/build/site/` se puede servir desde un alojamiento estático.

### Recompilar después de un cambio

Abre **CMD** y ejecuta estos comandos desde la raíz del proyecto. Si ya tienes el servidor abierto, usa otra terminal.

```bat
cd /d D:\git\3d
set "JAVA_HOME=C:\java\jdk-21.0.2"
web\gradlew.bat -p web buildWeb
```

Si tu JDK 21 está instalado en otra carpeta, ajusta `JAVA_HOME`. Cuando Gradle muestre `BUILD SUCCESSFUL`, la compilación actualizada estará en `web/build/site/`. Si el servidor sigue en marcha, pulsa **Ctrl+F5** en la galería para cargar la versión nueva. Si está detenido, arráncalo con el comando de arriba.

### Publicar con GitHub Pages

En GitHub, abre **Settings → Pages** y selecciona **GitHub Actions** como origen. El flujo `.github/workflows/pages.yml` usa JDK 21, ejecuta `buildWeb` y publica `web/build/site/` cuando subes cambios a `main`.

Puedes lanzarlo manualmente desde **Actions → Publicar galería web → Run workflow** y comprobar el enlace en el resultado del trabajo `deploy`.
