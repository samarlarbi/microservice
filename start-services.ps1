# Script de démarrage des services microservices
# Utilisation: .\start-services.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Démarrage des Services Microservices" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Vérifier si RabbitMQ est accessible
Write-Host "Vérification de RabbitMQ..." -ForegroundColor Yellow
try {
    $rabbitmq = Test-NetConnection -ComputerName localhost -Port 5672 -WarningAction SilentlyContinue
    if ($rabbitmq.TcpTestSucceeded) {
        Write-Host "✓ RabbitMQ est accessible sur le port 5672" -ForegroundColor Green
    } else {
        Write-Host "✗ RabbitMQ n'est pas accessible sur le port 5672" -ForegroundColor Red
        Write-Host "  Veuillez démarrer RabbitMQ avant de continuer" -ForegroundColor Yellow
        Write-Host "  Option 1: docker-compose up -d" -ForegroundColor Yellow
        Write-Host "  Option 2: Installer RabbitMQ manuellement" -ForegroundColor Yellow
        Read-Host "Appuyez sur Entrée pour continuer quand même (ou Ctrl+C pour annuler)"
    }
} catch {
    Write-Host "✗ Impossible de vérifier RabbitMQ" -ForegroundColor Red
    Write-Host "  Veuillez démarrer RabbitMQ avant de continuer" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Démarrage des services dans l'ordre..." -ForegroundColor Yellow
Write-Host ""

# Fonction pour démarrer un service
function Start-Service {
    param(
        [string]$ServiceName,
        [string]$ServicePath,
        [int]$Port
    )
    
    Write-Host "Démarrage de $ServiceName (port $Port)..." -ForegroundColor Cyan
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\$ServicePath'; mvn spring-boot:run" -WindowStyle Normal
    Start-Sleep -Seconds 10
    Write-Host "✓ $ServiceName démarré" -ForegroundColor Green
    Write-Host ""
}

# Démarrer les services dans l'ordre
Start-Service "Eureka Discovery" "eureka-discovery" 8761
Start-Sleep -Seconds 15

Start-Service "API Gateway" "api-gateway" 8080
Start-Sleep -Seconds 10

Start-Service "Auth Service" "auth-service" 8081
Start-Sleep -Seconds 10

Start-Service "Catalog Service" "catalog-service" 8082
Start-Sleep -Seconds 10

Start-Service "Borrowing Service" "borrowing-service" 8083
Start-Sleep -Seconds 10

Start-Service "Notification Service" "notification-service" 8084
Start-Sleep -Seconds 10

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Tous les services sont en cours de démarrage" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Vérifications:" -ForegroundColor Yellow
Write-Host "1. Eureka Dashboard: http://localhost:8761" -ForegroundColor White
Write-Host "2. API Gateway: http://localhost:8080" -ForegroundColor White
Write-Host "3. RabbitMQ Management: http://localhost:15672 (guest/guest)" -ForegroundColor White
Write-Host ""
Write-Host "Attendez 30-60 secondes que tous les services démarrent complètement" -ForegroundColor Yellow
Write-Host ""



