Imágenes Media DB Android
=========================

Uso:
1) En la app desktop "Base de Datos de Imagenes", pulse "Generar base de datos".
2) Se creará en el Escritorio la carpeta "BaseDeDatosImagenes".
   Debe incluir:
   - imagenes_media.db  (SQLite, recomendado)
   - database.json      (respaldo/compatibilidad)
   - carpetas Películas/Novelas/Series con las imágenes
3) Copie la carpeta completa "BaseDeDatosImagenes" al teléfono Android.
4) Abra esta app Android.
5) Pulse "Cargar base de datos" y seleccione la carpeta "BaseDeDatosImagenes".
6) Elija Películas, Novelas o Series y luego el tipo/género.

La app Android prefiere SQLite (imagenes_media.db). Si no existe, intenta cargar database.json.

Proyecto listo para abrir en Android Studio.
Para compilar APK desde consola: gradle assembleDebug
