# ADB inalámbrico estándar en Windows

Esta guía usa `adb.exe` oficial de [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools) y la función **Depuración inalámbrica** del televisor.

1. Extrae Platform-Tools en una ruta estable, por ejemplo `C:\Android\platform-tools`.
2. En el televisor, activa **Opciones para desarrolladores → Depuración inalámbrica** y abre **Emparejar dispositivo**.
3. En PowerShell, ejecuta el emparejamiento con la dirección y el código temporales de esa pantalla:

   ```powershell
   C:\Android\platform-tools\adb.exe pair <IP>:<puerto-de-emparejamiento> <código>
   ```

4. Regresa a la pantalla principal de Depuración inalámbrica y conéctate al puerto que aparece allí. No tiene por qué ser el mismo puerto de emparejamiento:

   ```powershell
   C:\Android\platform-tools\adb.exe connect <IP>:<puerto-de-depuración>
   C:\Android\platform-tools\adb.exe devices -l
   ```

5. Para que los scripts del repositorio usen esa misma instancia de ADB:

   ```powershell
   $env:TV_ADB_BINARY = 'C:\Android\platform-tools\adb.exe'
   $env:TV_HOST = '<IP>:<puerto-de-depuración>'
   ```

El código de emparejamiento es temporal; no lo publiques. Mantén el televisor conectado a tu Wi-Fi habitual.
