# Solución de problemas

## ADB no detecta el televisor

1. Confirma que el PC y el televisor estén en la misma Wi-Fi.
2. En Depuración inalámbrica, usa **Emparejar dispositivo** con `adb pair IP:puerto código`.
3. Después ejecuta `adb connect IP:puerto` usando el puerto principal de Depuración inalámbrica. No reutilices el puerto de emparejamiento.
4. Comprueba `adb devices -l`; el estado debe ser `device`.
5. Mantén encendida la depuración inalámbrica mientras uses el launcher por ADB.

## Windows no reconoce `adb`

Instala Android SDK Platform-Tools desde la [página oficial de Android](https://developer.android.com/tools/releases/platform-tools). Añade la carpeta `platform-tools` al `PATH` o configura `TV_ADB_BINARY` con la ruta completa a `adb.exe`.

## La compilación no encuentra Java o Android SDK

Usa un JDK 17 y Android SDK Platform 34 con Build-Tools 34.0.0. `JAVA_HOME` debe apuntar a la carpeta del JDK y `ANDROID_HOME` a la carpeta raíz del SDK. Ejecuta la compilación desde PowerShell en `launcher` o usa el script `launcher\build-and-install.ps1` desde la raíz.

## Inicio no abre el launcher

Deja habilitado Google TV Home. Instala con `-StockLauncher none -HomeKeyService`, abre el servicio **Home button** en Accesibilidad si Android lo solicita y prueba el botón Inicio del mando. Si el servicio de Inicio no funciona en ese firmware, elige manualmente Solo Leveling como aplicación de inicio predeterminada.

## No aparecen los fondos

El repositorio deja `themes/solo-leveling-glass/wallpapers/` vacío. Añade al menos una imagen compatible y vuelve a aplicar el tema con `tools\theme.ps1`. Usa archivos propios o con licencia que permita su uso.

## Restablecer el aspecto

Ejecuta `tools\theme.ps1 -TvHost $env:TV_HOST -Reset`. Esto retira los archivos de configuración y fondos del tema; no desinstala el launcher ni modifica la red del televisor.
