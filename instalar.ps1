# Script de Instalacion - Veterinaria v2
# Ejecutar desde: D:\Proyecto Duoc\veterinaria_v2

$adb = "D:\appdata\platform-tools\adb.exe"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  INSTALACION VETERINARIA V2" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Verificar ADB
if (-not (Test-Path $adb)) {
    Write-Host "ERROR: ADB no encontrado en $adb" -ForegroundColor Red
    Write-Host "Instala Android SDK Platform Tools primero`n" -ForegroundColor Yellow
    exit 1
}

# Verificar dispositivo
Write-Host "[1/4] Verificando dispositivo..." -ForegroundColor Yellow
$devices = & $adb devices 2>&1 | Select-String "device$"
if (-not $devices) {
    Write-Host "   ERROR: No hay dispositivo conectado" -ForegroundColor Red
    Write-Host "   Conecta tu celular por USB y activa Depuracion USB`n" -ForegroundColor Yellow
    exit 1
}
Write-Host "   OK Dispositivo conectado`n" -ForegroundColor Green

# Desinstalar version anterior
Write-Host "[2/4] Desinstalando version anterior..." -ForegroundColor Yellow
& $adb uninstall com.example.veterinaria_v2 2>&1 | Out-Null
Write-Host "   OK`n" -ForegroundColor Green

# Compilar APK
Write-Host "[3/4] Compilando APK..." -ForegroundColor Yellow
.\gradlew assembleDebug --no-daemon 2>&1 | Out-Null
if (-not (Test-Path "app\build\outputs\apk\debug\app-debug.apk")) {
    Write-Host "   ERROR: No se pudo compilar el APK" -ForegroundColor Red
    Write-Host "   Ejecuta: .\gradlew assembleDebug`n" -ForegroundColor Yellow
    exit 1
}
Write-Host "   OK APK compilado`n" -ForegroundColor Green

# Instalar APK
Write-Host "[4/4] Instalando en dispositivo..." -ForegroundColor Yellow
$result = & $adb install "app\build\outputs\apk\debug\app-debug.apk" 2>&1
if ($result -match "Success") {
    Write-Host "   OK Instalado exitosamente`n" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  INSTALACION COMPLETADA" -ForegroundColor Green
    Write-Host "========================================`n" -ForegroundColor Green
    Write-Host "Abre la app 'veterinaria_v2' en tu celular`n" -ForegroundColor Cyan
} else {
    Write-Host "   ERROR: $result" -ForegroundColor Red
    exit 1
}

