# Tema incluido

Este repositorio mantiene un perfil visual principal: [Solo Leveling Glass](solo-leveling-glass/README.md).

Para aplicarlo en Windows, crea el entorno Python indicado en la guía raíz, conecta el televisor con ADB y ejecuta:

```powershell
powershell -ExecutionPolicy Bypass -File tools\theme.ps1 -TvHost $env:TV_HOST themes\solo-leveling-glass
```

El esquema completo de opciones del launcher está en `launcher/app/src/main/res/values/config.xml`. No se distribuyen fondos; coloca únicamente imágenes propias o con licencia compatible en la carpeta `wallpapers/` del tema.
