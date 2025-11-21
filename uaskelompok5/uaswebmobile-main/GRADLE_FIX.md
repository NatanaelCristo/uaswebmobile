# Solusi untuk Error Gradle Daemon

## Masalah
Error: `Unrecognized option: --add-opens` terjadi karena menggunakan **JDK 1.8** sedangkan proyek membutuhkan **JDK 11 atau lebih tinggi**.

## Solusi 1: Upgrade ke JDK 11+ (DISARANKAN)

### Langkah-langkah:

1. **Download JDK 11 atau lebih tinggi:**
   - Download dari: https://adoptium.net/ (Eclipse Temurin)
   - Atau: https://www.oracle.com/java/technologies/downloads/
   - Pilih versi **JDK 11, 17, atau 21** (LTS versions)

2. **Install JDK:**
   - Install JDK ke folder, contoh: `C:\Program Files\Java\jdk-11` atau `C:\Program Files\Java\jdk-17`

3. **Set JAVA_HOME di Windows:**

   **Via PowerShell (Sementara):**
   ```powershell
   # Set untuk session saat ini
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-11"
   $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
   
   # Verifikasi
   java -version
   ```

   **Via System Environment Variables (Permanen):**
   - Tekan `Win + R`, ketik `sysdm.cpl`, Enter
   - Tab **Advanced** → **Environment Variables**
   - Di **System Variables**, klik **New**
   - Variable name: `JAVA_HOME`
   - Variable value: `C:\Program Files\Java\jdk-11` (sesuaikan path)
   - Klik **OK**
   - Edit **Path** variable, tambahkan: `%JAVA_HOME%\bin`
   - Klik **OK** pada semua dialog
   - **Restart** PowerShell/CMD

4. **Verifikasi:**
   ```powershell
   java -version
   # Harus menunjukkan versi 11 atau lebih tinggi
   
   echo $env:JAVA_HOME
   # Harus menunjukkan path JDK yang benar
   ```

5. **Stop Gradle Daemon lama:**
   ```powershell
   .\gradlew.bat --stop
   ```

6. **Build ulang:**
   ```powershell
   .\gradlew.bat clean build
   ```

---

## Solusi 2: Gunakan Java 8 (SEMENTARA - TIDAK DISARANKAN)

Jika tidak bisa upgrade JDK sekarang, edit `gradle.properties`:

1. **Buka file:** `gradle.properties`

2. **Ganti baris ini:**
   ```properties
   org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8 --add-opens=...
   ```
   
   **Dengan:**
   ```properties
   org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
   ```

3. **Tapi Anda juga perlu mengubah `build.gradle`:**
   - Ubah `sourceCompatibility` dan `targetCompatibility` dari `JavaVersion.VERSION_11` ke `JavaVersion.VERSION_1_8`
   - **CATATAN:** Ini mungkin menyebabkan masalah kompatibilitas dengan beberapa library modern

---

## Solusi 3: Gunakan Android Studio JDK

Android Studio biasanya sudah include JDK. Anda bisa menggunakan JDK dari Android Studio:

1. **Cari lokasi JDK Android Studio:**
   - Biasanya di: `C:\Program Files\Android\Android Studio\jbr`
   - Atau: `C:\Users\[Username]\AppData\Local\Android\Sdk\jbr`

2. **Set JAVA_HOME ke lokasi tersebut:**
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
   $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
   ```

3. **Verifikasi dan build:**
   ```powershell
   java -version
   .\gradlew.bat --stop
   .\gradlew.bat clean build
   ```

---

## Troubleshooting

### Jika masih error setelah upgrade:

1. **Stop semua Gradle daemon:**
   ```powershell
   .\gradlew.bat --stop
   ```

2. **Hapus cache Gradle:**
   ```powershell
   Remove-Item -Recurse -Force $env:USERPROFILE\.gradle\daemon
   ```

3. **Clean project:**
   ```powershell
   .\gradlew.bat clean
   ```

4. **Build ulang:**
   ```powershell
   .\gradlew.bat build
   ```

### Check versi Java yang digunakan Gradle:
```powershell
.\gradlew.bat --version
```

---

## Rekomendasi

**Gunakan JDK 11 atau 17 (LTS)** karena:
- Proyek ini dikonfigurasi untuk Java 11
- Library modern membutuhkan Java 11+
- Android Studio terbaru juga menggunakan Java 11+

