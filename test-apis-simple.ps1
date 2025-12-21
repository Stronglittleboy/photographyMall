# Photography Miniprogram API Testing Script
Write-Host "Starting API Tests..." -ForegroundColor Green

$baseUrl = "http://localhost:8080"
$tests = @()

# Test Shop Info
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/v1/shop/info" -Method GET
    if ($response.success) {
        Write-Host "[PASS] Shop Info API" -ForegroundColor Green
        $tests += "Shop Info: PASS"
    } else {
        Write-Host "[FAIL] Shop Info API" -ForegroundColor Red
        $tests += "Shop Info: FAIL"
    }
} catch {
    Write-Host "[ERROR] Shop Info API: $($_.Exception.Message)" -ForegroundColor Red
    $tests += "Shop Info: ERROR"
}

# Test Services
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/v1/services/discounts" -Method GET
    if ($response.success) {
        Write-Host "[PASS] Discounts API" -ForegroundColor Green
        $tests += "Discounts: PASS"
    } else {
        Write-Host "[FAIL] Discounts API" -ForegroundColor Red
        $tests += "Discounts: FAIL"
    }
} catch {
    Write-Host "[ERROR] Discounts API: $($_.Exception.Message)" -ForegroundColor Red
    $tests += "Discounts: ERROR"
}

# Test Categories
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/v1/services/categories" -Method GET
    if ($response.success) {
        Write-Host "[PASS] Categories API" -ForegroundColor Green
        $tests += "Categories: PASS"
    } else {
        Write-Host "[FAIL] Categories API" -ForegroundColor Red
        $tests += "Categories: FAIL"
    }
} catch {
    Write-Host "[ERROR] Categories API: $($_.Exception.Message)" -ForegroundColor Red
    $tests += "Categories: ERROR"
}

# Test Booking Services
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/v1/services/booking" -Method GET
    if ($response.success) {
        Write-Host "[PASS] Booking Services API" -ForegroundColor Green
        $tests += "Booking: PASS"
    } else {
        Write-Host "[FAIL] Booking Services API" -ForegroundColor Red
        $tests += "Booking: FAIL"
    }
} catch {
    Write-Host "[ERROR] Booking Services API: $($_.Exception.Message)" -ForegroundColor Red
    $tests += "Booking: ERROR"
}

# Test Health Check
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/actuator/health" -Method GET
    if ($response.status -eq "UP") {
        Write-Host "[PASS] Health Check" -ForegroundColor Green
        $tests += "Health: PASS"
    } else {
        Write-Host "[FAIL] Health Check" -ForegroundColor Red
        $tests += "Health: FAIL"
    }
} catch {
    Write-Host "[ERROR] Health Check: $($_.Exception.Message)" -ForegroundColor Red
    $tests += "Health: ERROR"
}

Write-Host "`nTest Summary:" -ForegroundColor Yellow
$tests | ForEach-Object { Write-Host "  $_" }

$passCount = ($tests | Where-Object { $_ -like "*PASS*" }).Count
Write-Host "`nTotal Passed: $passCount/5" -ForegroundColor Cyan