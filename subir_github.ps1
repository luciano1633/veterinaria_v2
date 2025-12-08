# Script para subir el proyecto Veterinaria v2 a GitHub
# Asegúrate de tener Git instalado y configurado

Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "  Subiendo Veterinaria v2 a GitHub" -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

# Verificar si Git está instalado
try {
    $gitVersion = git --version
    Write-Host "✓ Git encontrado: $gitVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Git no está instalado. Por favor instala Git primero." -ForegroundColor Red
    exit 1
}

# Cambiar al directorio del proyecto
Set-Location "D:\Proyecto Duoc\veterinaria_v2"
Write-Host "✓ Directorio del proyecto: $(Get-Location)" -ForegroundColor Green

# Verificar si hay cambios
$status = git status --porcelain
if ($status) {
    Write-Host "✓ Cambios detectados, preparando para commit..." -ForegroundColor Yellow
} else {
    Write-Host "! No hay cambios para subir" -ForegroundColor Yellow
}

# Agregar todos los archivos
Write-Host ""
Write-Host "Agregando archivos..." -ForegroundColor Cyan
git add .

# Crear commit
$commitMessage = Read-Host "Ingresa el mensaje del commit (o presiona Enter para usar el predeterminado)"
if ([string]::IsNullOrWhiteSpace($commitMessage)) {
    $commitMessage = "Actualizacion del proyecto - $(Get-Date -Format 'yyyy-MM-dd HH:mm')"
}

Write-Host "Creando commit..." -ForegroundColor Cyan
git commit -m "$commitMessage"

# Configurar branch main
Write-Host "Configurando branch main..." -ForegroundColor Cyan
git branch -M main

# Verificar/configurar remoto
$remoteUrl = "https://github.com/luciano1633/veterinaria_v2.git"
$remotes = git remote
if ($remotes -contains "origin") {
    Write-Host "✓ Remoto 'origin' ya configurado" -ForegroundColor Green
} else {
    Write-Host "Configurando remoto..." -ForegroundColor Cyan
    git remote add origin $remoteUrl
}

# Preguntar si hacer push forzado o normal
Write-Host ""
Write-Host "¿Deseas hacer un push forzado? (s/n)" -ForegroundColor Yellow
Write-Host "Nota: El push forzado sobrescribirá el repositorio remoto" -ForegroundColor Yellow
$forcePush = Read-Host

Write-Host ""
Write-Host "Subiendo a GitHub..." -ForegroundColor Cyan

if ($forcePush -eq "s" -or $forcePush -eq "S") {
    git push -u origin main --force
    Write-Host "✓ Push forzado completado" -ForegroundColor Green
} else {
    git push -u origin main
    Write-Host "✓ Push completado" -ForegroundColor Green
}

Write-Host ""
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "  ✓ Proyecto subido exitosamente!" -ForegroundColor Green
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "URL del repositorio: $remoteUrl" -ForegroundColor Cyan
Write-Host ""

# Abrir el repositorio en el navegador
$openBrowser = Read-Host "¿Deseas abrir el repositorio en el navegador? (s/n)"
if ($openBrowser -eq "s" -or $openBrowser -eq "S") {
    Start-Process $remoteUrl
}

