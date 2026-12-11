@echo off
setlocal
cd /d "%~dp0"

echo ================================================
echo COMPETIA - Build and Run (JDK 25 + PostgreSQL)
echo ================================================

if not exist "pom.xml" (
  echo ERROR: pom.xml tidak ditemukan. Jalankan file ini dari folder proyek utama.
  pause
  exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: JDK 25 belum terpasang atau belum masuk PATH.
  pause
  exit /b 1
)
where javac >nul 2>nul
if errorlevel 1 (
  echo ERROR: JDK tidak lengkap. Perintah javac tidak ditemukan.
  pause
  exit /b 1
)
for /f "tokens=3" %%v in ('java -XshowSettings:properties -version 2^>^&1 ^| findstr /c:"java.specification.version"') do set JAVA_SPEC_VERSION=%%v
if not "%JAVA_SPEC_VERSION%"=="25" (
  echo ERROR: Proyek ini membutuhkan JDK 25. Versi terdeteksi: %JAVA_SPEC_VERSION%
  java -version
  pause
  exit /b 1
)
java -version

if not exist ".env" (
  copy ".env.example" ".env" >nul
  echo File .env dibuat dari template. Edit koneksi PostgreSQL dan akun ROOT terlebih dahulu.
  pause
  exit /b 1
)

REM Versi lama menaruh React di folder frontend\ sehingga ikut ter-bundle oleh Vaadin.
REM Source React sekarang ada di client\; folder frontend\ lama tidak boleh ada lagi.
if exist "frontend\src\App.tsx" (
  echo ERROR: Folder frontend\ dari versi lama masih ada. Hapus folder frontend\ (source React sekarang di client\^).
  pause
  exit /b 1
)
if exist "src\main\bundles\prod.bundle" del /q "src\main\bundles\prod.bundle"

call "%~dp0mvnw.cmd" -B clean verify -Pproduction
if errorlevel 1 (
  echo BUILD GAGAL. Periksa error Maven di atas.
  pause
  exit /b 1
)

echo.
echo Build berhasil. Menjalankan COMPETIA...
echo Buka http://localhost:8081 pada browser.
echo Tekan Ctrl+C untuk menghentikan aplikasi.
java -jar "target\ifs25059-proyek-pbo2026-springboot-competia-1.0.0-SNAPSHOT.jar"
endlocal
