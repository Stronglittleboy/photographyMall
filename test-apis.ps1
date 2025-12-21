# Photography Miniprogram API Testing Script
# 蔓莎公主摄影小程序API测试脚本

Write-Host "🔍 开始测试蔓莎公主摄影小程序API..." -ForegroundColor Green

$baseUrl = "http://localhost:8080"
$results = @()

# Test 1: Shop Info API
Write-Host "`n📍 测试店铺信息API..." -ForegroundColor Yellow
try {
    $shopInfo = Invoke-RestMethod -Uri "$baseUrl/api/v1/shop/info" -Method GET -TimeoutSec 10
    if ($shopInfo.success) {
        Write-Host "✅ 店铺信息API测试通过" -ForegroundColor Green
        Write-Host "   店铺名称: $($shopInfo.data.name)" -ForegroundColor Cyan
        Write-Host "   营业时间: $($shopInfo.data.businessHours)" -ForegroundColor Cyan
        $results += @{Test="Shop Info"; Status="PASS"; Message="API响应正常"}
    } else {
        Write-Host "❌ 店铺信息API返回失败" -ForegroundColor Red
        $results += @{Test="Shop Info"; Status="FAIL"; Message=$shopInfo.message}
    }
} catch {
    Write-Host "❌ 店铺信息API请求失败: $($_.Exception.Message)" -ForegroundColor Red
    $results += @{Test="Shop Info"; Status="ERROR"; Message=$_.Exception.Message}
}

# Test 2: Services - Discounts
Write-Host "`n💰 测试优惠信息API..." -ForegroundColor Yellow
try {
    $discounts = Invoke-RestMethod -Uri "$baseUrl/api/v1/services/discounts" -Method GET -TimeoutSec 10
    if ($discounts.success) {
        Write-Host "✅ 优惠信息API测试通过" -ForegroundColor Green
        Write-Host "   优惠项目数量: $($discounts.data.Count)" -ForegroundColor Cyan
        $results += @{Test="Discounts"; Status="PASS"; Message="返回$($discounts.data.Count)个优惠项目"}
    } else {
        Write-Host "❌ 优惠信息API返回失败" -ForegroundColor Red
        $results += @{Test="Discounts"; Status="FAIL"; Message=$discounts.message}
    }
} catch {
    Write-Host "❌ 优惠信息API请求失败: $($_.Exception.Message)" -ForegroundColor Red
    $results += @{Test="Discounts"; Status="ERROR"; Message=$_.Exception.Message}
}

# Test 3: Services - Categories
Write-Host "`n📂 测试服务分类API..." -ForegroundColor Yellow
try {
    $categories = Invoke-RestMethod -Uri "$baseUrl/api/v1/services/categories" -Method GET -TimeoutSec 10
    if ($categories.success) {
        Write-Host "✅ 服务分类API测试通过" -ForegroundColor Green
        Write-Host "   分类数量: $($categories.data.Count)" -ForegroundColor Cyan
        $results += @{Test="Categories"; Status="PASS"; Message="返回$($categories.data.Count)个服务分类"}
    } else {
        Write-Host "❌ 服务分类API返回失败" -ForegroundColor Red
        $results += @{Test="Categories"; Status="FAIL"; Message=$categories.message}
    }
} catch {
    Write-Host "❌ 服务分类API请求失败: $($_.Exception.Message)" -ForegroundColor Red
    $results += @{Test="Categories"; Status="ERROR"; Message=$_.Exception.Message}
}

# Test 4: Services - Booking
Write-Host "`n📅 测试预约服务API..." -ForegroundColor Yellow
try {
    $booking = Invoke-RestMethod -Uri "$baseUrl/api/v1/services/booking" -Method GET -TimeoutSec 10
    if ($booking.success) {
        Write-Host "✅ 预约服务API测试通过" -ForegroundColor Green
        Write-Host "   预约服务数量: $($booking.data.Count)" -ForegroundColor Cyan
        $results += @{Test="Booking Services"; Status="PASS"; Message="返回$($booking.data.Count)个预约服务"}
    } else {
        Write-Host "❌ 预约服务API返回失败" -ForegroundColor Red
        $results += @{Test="Booking Services"; Status="FAIL"; Message=$booking.message}
    }
} catch {
    Write-Host "❌ 预约服务API请求失败: $($_.Exception.Message)" -ForegroundColor Red
    $results += @{Test="Booking Services"; Status="ERROR"; Message=$_.Exception.Message}
}

# Test 5: Health Check
Write-Host "`n🏥 测试应用健康检查..." -ForegroundColor Yellow
try {
    $health = Invoke-RestMethod -Uri "$baseUrl/actuator/health" -Method GET -TimeoutSec 10
    if ($health.status -eq "UP") {
        Write-Host "✅ 应用健康检查通过" -ForegroundColor Green
        $results += @{Test="Health Check"; Status="PASS"; Message="应用状态正常"}
    } else {
        Write-Host "❌ 应用健康检查失败" -ForegroundColor Red
        $results += @{Test="Health Check"; Status="FAIL"; Message="应用状态: $($health.status)"}
    }
} catch {
    Write-Host "❌ 健康检查请求失败: $($_.Exception.Message)" -ForegroundColor Red
    $results += @{Test="Health Check"; Status="ERROR"; Message=$_.Exception.Message}
}

# Test 6: File Management (optional)
Write-Host "`n📁 测试文件管理API..." -ForegroundColor Yellow
try {
    $files = Invoke-RestMethod -Uri "$baseUrl/api/v1/files/list?category=banner" -Method GET -TimeoutSec 10
    if ($files.success) {
        Write-Host "✅ 文件管理API测试通过" -ForegroundColor Green
        Write-Host "   轮播图数量: $($files.data.Count)" -ForegroundColor Cyan
        $results += @{Test="File Management"; Status="PASS"; Message="返回$($files.data.Count)个轮播图"}
    } else {
        Write-Host "❌ 文件管理API返回失败" -ForegroundColor Red
        $results += @{Test="File Management"; Status="FAIL"; Message=$files.message}
    }
} catch {
    Write-Host "❌ 文件管理API请求失败: $($_.Exception.Message)" -ForegroundColor Red
    $results += @{Test="File Management"; Status="ERROR"; Message=$_.Exception.Message}
}

# Summary
Write-Host "`n📊 测试结果汇总:" -ForegroundColor Magenta
Write-Host "=" * 50 -ForegroundColor Gray

$passCount = ($results | Where-Object {$_.Status -eq "PASS"}).Count
$failCount = ($results | Where-Object {$_.Status -eq "FAIL"}).Count
$errorCount = ($results | Where-Object {$_.Status -eq "ERROR"}).Count

foreach ($result in $results) {
    $color = switch ($result.Status) {
        "PASS" { "Green" }
        "FAIL" { "Red" }
        "ERROR" { "DarkRed" }
    }
    Write-Host "[$($result.Status)] $($result.Test): $($result.Message)" -ForegroundColor $color
}

Write-Host "`n总计: $($results.Count) 个测试" -ForegroundColor White
Write-Host "通过: $passCount" -ForegroundColor Green
Write-Host "失败: $failCount" -ForegroundColor Red  
Write-Host "错误: $errorCount" -ForegroundColor DarkRed

if ($failCount -eq 0 -and $errorCount -eq 0) {
    Write-Host "`n🎉 所有API测试通过！系统运行正常。" -ForegroundColor Green
} else {
    Write-Host "`n⚠️  发现问题，请检查失败的API接口。" -ForegroundColor Yellow
}

Write-Host "`n💡 提示: 可以导入 postman-collection.json 到Postman进行更详细的测试" -ForegroundColor Cyan