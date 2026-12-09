# WiFi Dongle Toolkit

Aplikasi Android sederhana untuk dongle WiFi eksternal di HP rooted.

Fitur:
- Cek status dongle dan interface
- Monitor mode hidup/mati
- Scan jaringan
- Menjalankan airodump-ng dari Termux
- Tes injection untuk jaringan sendiri
- Menyiapkan interface sebelum dongle dicabut

Interface bawaan: `wlan2`.

## Build APK

Push folder ini ke repository GitHub, lalu buka **Actions → Build APK → Run workflow**. Unduh artifact `WiFiToolkit-debug-apk`, ekstrak, lalu install `app-debug.apk`.

Aplikasi meminta akses root melalui KernelSU Next saat perintah pertama dijalankan.
