# Solo Leveling TV Launcher

Un launcher ligero para Android TV y Google TV con una interfaz inspirada en el sistema de rangos de *Solo Leveling*: paneles de vidrio, bordes cian, navegación con control remoto y fondos rotativos. El tema se ajustó para un HYUNDAI 4KU Google TV-E.

![Identidad visual Solo Leveling TV](assets/solo-leveling-banner.svg)

> Esta es una adaptación comunitaria de CleanYourTV. El motor del launcher conserva su paquete Android original para permitir actualizar la instalación existente en el televisor. Consulta [Licencia y atribución](#licencia-y-atribución).

## Vista previa

![Vista previa del diseño Solo Leveling Glass](themes/solo-leveling-glass/screenshot.jpg)

La imagen es una **maqueta del diseño**, no una captura fotográfica del televisor. No se distribuyen fondos ni ilustraciones oficiales de la serie. La carpeta de tema incluye el espacio para que añadas imágenes propias o con permiso de uso.

## Funciones

- Inicio para TV con navegación por flechas y botón OK del control remoto.
- Dock translúcido con foco cian y nombres de aplicaciones, sin círculo alrededor de los iconos.
- Saludo «Jugador», reloj, fecha, red y accesos a Entradas, Ajustes y Todas las apps.
- Fondos locales rotativos; el proyecto no descarga ni incorpora arte de terceros.
- Configuración inicial en español para Netflix, YouTube, Paramount+, FlujoTV y Downloader.
- Conexión por ADB inalámbrico, sin cable USB ni acceso root.
- Se conserva el launcher original y no se desactiva el servicio `setupwraith` que mantiene la conexión Wi-Fi.

## Instalar desde Windows

### Requisitos

- Windows 10 u 11, PowerShell y Git.
- Android SDK Platform-Tools (`adb.exe`; [descarga oficial](https://developer.android.com/tools/releases/platform-tools)).
- Python 3, JDK 17 y Android SDK Platform 34 con Build-Tools 34.0.0.
- Televisor y PC en la misma red Wi-Fi.

### 1. Clona el proyecto

```powershell
git clone https://github.com/7SevenTTV/solo-leveling-tv-launcher.git
cd solo-leveling-tv-launcher
```

### 2. Empareja ADB inalámbrico

En el televisor, abre **Ajustes → Sistema → Acerca de** y pulsa varias veces sobre **Compilación** para activar las opciones de desarrollador. Activa **Depuración inalámbrica**. Usa la dirección, el puerto y el código temporal que muestra la pantalla de emparejamiento:

```powershell
adb pair <IP-del-TV>:<puerto-de-emparejamiento> <código-temporal>
adb connect <IP-del-TV>:<puerto-de-depuración>
adb devices
```

Los puertos de emparejamiento y depuración pueden ser distintos. No publiques códigos ni direcciones privadas de tu televisor.

### 3. Prepara las herramientas

```powershell
py -3 -m venv tools\venv
tools\venv\Scripts\python.exe -m pip install -r tools\requirements.txt
$env:TV_HOST = "<IP-del-TV>:<puerto-de-depuración>"
$env:TV_ADB_BINARY = "C:\Android\platform-tools\adb.exe"
```

Cambia `TV_ADB_BINARY` por la ubicación real de `adb.exe`. Instala Android SDK Platform 34 y Build-Tools 34.0.0 con Android Studio o `sdkmanager`.

### 4. Compila e instala

```powershell
powershell -ExecutionPolicy Bypass -File launcher\build-and-install.ps1 -TvHost $env:TV_HOST -StockLauncher none -HomeKeyService
```

El script instala el launcher, conserva Google TV Home habilitado y comprueba que Solo Leveling pueda abrirse. Autoriza el servicio **Home button** en Accesibilidad para redirigir Inicio; si el mando no responde bien, desactiva ese servicio y selecciona manualmente Solo Leveling como aplicación de inicio.

### 5. Aplica Solo Leveling Glass

```powershell
powershell -ExecutionPolicy Bypass -File tools\theme.ps1 -TvHost $env:TV_HOST themes\solo-leveling-glass
```

El tema ordena las apps como Netflix, YouTube, Paramount+, FlujoTV y Downloader. Para cambiar la lista, edita `dock_apps` en [config.json](themes/solo-leveling-glass/config.json).

## Personalizar los fondos

La carpeta `themes/solo-leveling-glass/wallpapers/` no contiene imágenes. Añade allí archivos `.jpg`, `.png` o `.webp` que sean tuyos o cuya licencia permita el uso y la redistribución. El tema los irá rotando; no añadas arte de *Solo Leveling* descargado de sitios de fondos sin permiso.

## Recuperación

- Restablecer la configuración del tema sin desinstalar el launcher:

  ```powershell
  powershell -ExecutionPolicy Bypass -File tools\theme.ps1 -TvHost $env:TV_HOST -Reset
  ```

- Para volver a Google TV Home, selecciónalo en los ajustes de aplicaciones predeterminadas del televisor. El instalador deja el launcher original habilitado.
- No desactives `com.google.android.tungsten.setupwraith` ni el servicio que tu televisor usa para Wi-Fi.
- Si ADB deja de conectar, consulta [Solución de problemas](docs/TROUBLESHOOTING.md).

## Estado del proyecto

La interfaz está pensada primero para televisores de recursos modestos. El perfil por defecto mantiene las animaciones y efectos pesados desactivados. El tema se probó en un HYUNDAI 4KU Google TV-E; otros firmwares pueden responder de forma distinta a Inicio, Entradas o Accesibilidad.

## Licencia y atribución

Este repositorio es una personalización comunitaria basada en el código de [Gathin23/CleanYourTV](https://github.com/Gathin23/cleanyourtv), distribuido bajo la licencia MIT. Se conserva el aviso de copyright del autor original. El diseño, la configuración del tema y esta guía son aportes de 7SevenTTV. *Solo Leveling* pertenece a sus respectivos titulares; este proyecto no está afiliado con ellos.
