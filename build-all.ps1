Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Building all Maven projects..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$projects = @("eurika", "gateway", "user", "book", "emprunter", "notification")

foreach ($project in $projects) {
    Write-Host ""
    Write-Host "Building $project..." -ForegroundColor Yellow
    Set-Location $project
    
    if (Test-Path "mvnw.cmd") {
        & .\mvnw.cmd clean package -DskipTests
        if ($LASTEXITCODE -ne 0) {
            Write-Host "ERROR: Failed to build $project" -ForegroundColor Red
            Set-Location ..
            exit 1
        }
    } else {
        Write-Host "ERROR: mvnw.cmd not found in $project" -ForegroundColor Red
        Set-Location ..
        exit 1
    }
    
    Set-Location ..
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "All projects built successfully!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "You can now run: docker-compose up --build" -ForegroundColor Cyan
