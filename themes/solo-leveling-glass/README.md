# Solo Leveling Glass

Tema comunitario para CleanYourTV, probado en un Hyundai 4KU Google TV-E con Android TV 14. Aplica una interfaz de cazador con tarjetas translúcidas, foco cian, el saludo «Jugador» y una colección rotativa de fondos cada 10 minutos.

## Instalación en Windows

Este tema requiere el launcher de este repositorio, incluida la opción `hunter_theme`. Para compilar e instalarlo desde PowerShell:

1. Instala [Android SDK Platform-Tools para Windows](https://developer.android.com/tools/releases/platform-tools), Python 3, JDK 17–22 y Android SDK Platform 34 con Build-Tools 34.0.0.
2. En el televisor, activa Depuración inalámbrica. En Windows, empareja con el puerto y código que aparecen en la pantalla de emparejamiento y luego conecta con el puerto principal que aparece en Depuración inalámbrica:

   ```powershell
   adb pair <IP-del-TV>:<puerto-de-emparejamiento> <código>
   adb connect <IP-del-TV>:<puerto-principal>
   ```

3. Desde la carpeta clonada, instala las dependencias de herramientas y compila/instala el launcher:

   ```powershell
   py -3 -m venv tools\venv
   tools\venv\Scripts\pip.exe install -r tools\requirements.txt
   $env:TV_HOST = "<IP-del-TV>:<puerto-principal>"
   $env:TV_ADB_BINARY = "C:\Android\platform-tools\adb.exe"
   powershell -ExecutionPolicy Bypass -File launcher\build-and-install.ps1 -TvHost $env:TV_HOST -HomeKeyService
   ```

   Cambia la ruta de `TV_ADB_BINARY` por donde instalaste Platform-Tools. Si el mando no necesita el servicio de Inicio, quita `-HomeKeyService`.

4. Coloca en `themes\solo-leveling-glass\wallpapers\` tres imágenes JPEG, PNG o WebP que tengas derecho a redistribuir o usar. Nómbralas `001.jpg`, `002.jpg` y `003.jpg` para que se muestren en ese orden. El repositorio no distribuye los fondos de Wallpaper Abyss; consulta `wallpapers.md`.
5. Aplica el tema:

   ```powershell
   powershell -ExecutionPolicy Bypass -File tools\theme.ps1 -TvHost $env:TV_HOST themes\solo-leveling-glass
   ```

El tema configura Netflix, YouTube, Paramount+, FlujoTV (`com.android.mgandroid`) y Downloader en ese orden. Edita `dock_apps` en `config.json` si no tienes las mismas aplicaciones. Conserva habilitado el launcher original hasta comprobar que Inicio funciona correctamente; no desactives `setupwraith` si administra la conexión Wi-Fi del televisor.

## Fondos y permisos

Los tres fondos usados en la instalación personal de referencia proceden de Wallpaper Abyss y sus fichas solo permiten uso privado y personal. No se incluyen aquí ni se ofrecen para redistribución. Usa imágenes propias o con una licencia que permita publicarlas. El script `tools/theme.ps1` carga automáticamente las imágenes locales de `wallpapers/` al televisor.

La imagen `screenshot.jpg` es una captura del propietario en su HYUNDAI 4KU Google TV-E; se tom? con el fondo temporalmente desactivado y no contiene las ilustraciones originales.
