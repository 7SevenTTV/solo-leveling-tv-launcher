# Tema Solo Leveling Glass

Perfil visual para el launcher de este repositorio: saludo «Jugador», superficies translúcidas, bordes cian y rotación opcional de fondos. Se ajustó para el HYUNDAI 4KU Google TV-E.

## Aplicar

Desde la carpeta raíz del repositorio, con ADB inalámbrico conectado y las herramientas preparadas:

```powershell
powershell -ExecutionPolicy Bypass -File tools\theme.ps1 -TvHost $env:TV_HOST themes\solo-leveling-glass
```

El perfil prioriza efectos ligeros para televisores con memoria limitada. Conserva `setupwraith` activo para mantener la conexión Wi-Fi del televisor.

## Personalizar

- Cambia las aplicaciones de `dock_apps` en `config.json` por los identificadores instalados en tu televisor.
- `wallpapers/` está vacío a propósito. Añade fondos propios o licenciados con nombres simples como `001.jpg`, `002.jpg` y `003.jpg`.
- `wallpaper_rotation_minutes` define el intervalo de rotación.
- Ejecuta el mismo comando con `-Reset` para retirar la configuración del tema:

  ```powershell
  powershell -ExecutionPolicy Bypass -File tools\theme.ps1 -TvHost $env:TV_HOST -Reset
  ```

La vista previa `screenshot.jpg` es una maqueta creada para documentar el diseño; no es una captura real del televisor. No se incluyen imágenes oficiales de *Solo Leveling*.
