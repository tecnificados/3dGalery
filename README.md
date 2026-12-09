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
- **F2** para alternar entre castellano e inglés.
- **Esc** para cerrar la galería.

La galería arranca en pantalla completa y en castellano. Puedes acercarte a los cuadros para ver la obra y leer su cartela. Las paredes limitan el recorrido.


## Textos de la galería

Las traducciones están en `src/main/resources/galeria/textos.properties` (castellano) y `src/main/resources/galeria/textos_en.properties` (inglés). Ambos archivos usan las mismas claves.
