# Quick script to test end-to-end messaging

Write-Host "🔍 Step 1: Starting consumer..." -ForegroundColor Cyan
Set-Location application-consumer
$logDir = "C:\Users\antrophos\tmp"
if (-not (Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir -Force | Out-Null
}
Start-Process -FilePath ".\gradlew.bat" -ArgumentList "bootRun" -NoNewWindow -RedirectStandardOutput "$logDir\consumer.log" -RedirectStandardError "$logDir\consumer-error.log"
$CONSUMER_PID = $LASTEXITCODE
Write-Host "Consumer starting in background. Waiting for startup..." -ForegroundColor Yellow

# Wait for consumer to start
$MAX_ATTEMPTS = 20
$ATTEMPT = 0
while ($ATTEMPT -lt $MAX_ATTEMPTS) {
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:8082/api/health" -Method Get -ErrorAction Stop
        if ($response.status -eq "UP") {
            Write-Host "✅ Consumer is ready!" -ForegroundColor Green
            break
        }
    }
    catch {
        # Application not ready yet
    }
    Start-Sleep -Seconds 1
    $ATTEMPT++
}

Write-Host "🔍 Step 2: Starting producer..." -ForegroundColor Cyan
Set-Location ../application-producer
Start-Process -FilePath ".\gradlew.bat" -ArgumentList "bootRun" -NoNewWindow -RedirectStandardOutput "$logDir\producer.log" -RedirectStandardError "$logDir\producer-error.log"
$PRODUCER_PID = $LASTEXITCODE
Write-Host "Producer starting in background. Waiting for startup..." -ForegroundColor Yellow

# Wait for producer to start
$MAX_ATTEMPTS = 10
$ATTEMPT = 0
while ($ATTEMPT -lt $MAX_ATTEMPTS) {
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:8081/api/health" -Method Get -ErrorAction Stop
        if ($response.status -eq "UP") {
            Write-Host "✅ Producer is ready!" -ForegroundColor Green
            break
        }
    }
    catch {
        # Application not ready yet
    }
    Start-Sleep -Seconds 1
    $ATTEMPT++
}

Write-Host "🔍 Step 3: Sending test message..." -ForegroundColor Cyan
try {
    $body = @{
        message = "Hello from PowerShell test!"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:8081/api/messages/send" -Method Post -Body $body -ContentType "application/json"
    Write-Host "✅ Message sent: $($response.messageId)" -ForegroundColor Green
}
catch {
    Write-Host "❌ Failed to send message: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "⏳ Waiting for consumer to process message..." -ForegroundColor Yellow
Start-Sleep -Seconds 3

Write-Host "🔍 Step 4: Checking consumer messages..." -ForegroundColor Cyan
try {
    $messages = Invoke-RestMethod -Uri "http://localhost:8082/api/messages" -Method Get
    $messageCount = $messages.Count
    Write-Host "✅ Messages in consumer: $messageCount" -ForegroundColor Green
    if ($messageCount -gt 0) {
        Write-Host "`nRecent messages:" -ForegroundColor Cyan
        $messages | Select-Object -First 3 | ForEach-Object {
            Write-Host "  - Type: $($_.messageType) | Payload: $($_.payload.Substring(0, [Math]::Min(50, $_.payload.Length)))" -ForegroundColor Gray
        }
    }
}
catch {
    Write-Host "❌ Failed to get messages: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🔍 Step 5: Shutting down applications..." -ForegroundColor Cyan

# Find and kill the processes
$consumerProcess = Get-Process -Name "java" -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like "*ConsumerApplication*" }
$producerProcess = Get-Process -Name "java" -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like "*ProducerApplication*" }

if ($consumerProcess) {
    Write-Host "Stopping consumer (PID: $($consumerProcess.Id))..." -ForegroundColor Yellow
    $consumerProcess | Stop-Process -Force
}

if ($producerProcess) {
    Write-Host "Stopping producer (PID: $($producerProcess.Id))..." -ForegroundColor Yellow
    $producerProcess | Stop-Process -Force
}

# Also try to send shutdown requests via API
try {
    Invoke-RestMethod -Uri "http://localhost:8081/shutdown" -Method Post -TimeoutSec 2 -ErrorAction SilentlyContinue
}
catch {}

try {
    Invoke-RestMethod -Uri "http://localhost:8082/shutdown" -Method Post -TimeoutSec 2 -ErrorAction SilentlyContinue
}
catch {}

Write-Host "`n✅ Test complete!" -ForegroundColor Green
Write-Host "`n📝 Check logs in:" -ForegroundColor Yellow
Write-Host "  - Consumer log: C:\Users\antrophos\tmp\consumer.log" -ForegroundColor Gray
Write-Host "  - Producer log: C:\Users\antrophos\tmp\producer.log" -ForegroundColor Gray
Write-Host "  - Consumer error: C:\Users\antrophos\tmp\consumer-error.log" -ForegroundColor Gray
Write-Host "  - Producer error: C:\Users\antrophos\tmp\producer-error.log" -ForegroundColor Gray

Write-Host "`n💡 Tip: Use these commands to view logs:" -ForegroundColor Cyan
Write-Host "  tail -f C:\Users\antrophos\tmp\consumer.log" -ForegroundColor Gray
Write-Host "  tail -f C:\Users\antrophos\tmp\producer.log" -ForegroundColor Gray