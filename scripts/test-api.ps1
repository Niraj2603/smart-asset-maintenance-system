param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"

function Invoke-Api {
    param(
        [string]$Method,
        [string]$Path,
        [object]$Body = $null,
        [string]$Token = $null,
        [int]$ExpectedStatus = 200
    )

    $url = "$BaseUrl$Path"
    $args = @("-sS", "-X", $Method, $url, "-H", "Content-Type: application/json", "-w", "%{http_code}")
    if ($Token) {
        $args += @("-H", "Authorization: Bearer $Token")
    }
    if ($null -ne $Body) {
        $json = $Body | ConvertTo-Json -Depth 10 -Compress
        $args += @("-d", $json)
    }

    $raw = (& curl.exe @args) -join "`n"
    if ($raw.Length -lt 3) {
        throw "Empty response from $Path"
    }

    $status = [int]$raw.Substring($raw.Length - 3)
    $content = $raw.Substring(0, $raw.Length - 3).Trim()
    if ($status -ne $ExpectedStatus) {
        throw "Expected HTTP $ExpectedStatus for $Method $Path but got $status. Body: $content"
    }

    if ([string]::IsNullOrWhiteSpace($content)) {
        return $null
    }
    return $content | ConvertFrom-Json
}

function Assert-True {
    param(
        [bool]$Condition,
        [string]$Message
    )

    if (-not $Condition) {
        throw $Message
    }
}

Write-Host "Step 1: Login as admin"
$adminLogin = Invoke-Api -Method "POST" -Path "/api/auth/login" -Body @{
    username = "admin"
    password = "admin123"
}
$adminToken = $adminLogin.token
Assert-True ($adminLogin.role -eq "ADMIN") "Admin login did not return ADMIN role."

Write-Host "Step 2: Verify all 5 machines"
$machines = Invoke-Api -Method "GET" -Path "/api/machines" -Token $adminToken
Assert-True ($machines.Count -eq 5) "Expected 5 machines, got $($machines.Count)."

Write-Host "Step 3: Login as operator"
$operatorLogin = Invoke-Api -Method "POST" -Path "/api/auth/login" -Body @{
    username = "operator"
    password = "op123"
}
$operatorToken = $operatorLogin.token
Assert-True ($operatorLogin.role -eq "OPERATOR") "Operator login did not return OPERATOR role."

Write-Host "Step 4: Submit CRITICAL readings for M001"
Invoke-Api -Method "POST" -Path "/api/readings" -Token $operatorToken -Body @{
    machineId = "M001"
    readings = @(
        @{ parameterName = "Temperature"; parameterValue = 90; unit = "°C" },
        @{ parameterName = "Pressure"; parameterValue = 10; unit = "bar" },
        @{ parameterName = "Vibration"; parameterValue = 6; unit = "mm/s" }
    )
} | Out-Null
$m001 = Invoke-Api -Method "GET" -Path "/api/machines/M001" -Token $adminToken
Assert-True ($m001.healthStatus -eq "CRITICAL") "M001 did not become CRITICAL."

Write-Host "Step 5: Create maintenance ticket for M001"
$ticket = Invoke-Api -Method "POST" -Path "/api/tickets" -Token $adminToken -Body @{
    machineId = "M001"
    technicianName = "Ravi Patil"
    technicianId = "TECH-101"
    technicianMobile = "9876543210"
}
$m001 = Invoke-Api -Method "GET" -Path "/api/machines/M001" -Token $adminToken
Assert-True ($m001.isUnderMaintenance -eq $true) "M001 was not placed under maintenance."

Write-Host "Step 6: Verify operator readings are blocked during maintenance"
Invoke-Api -Method "POST" -Path "/api/readings" -Token $operatorToken -ExpectedStatus 400 -Body @{
    machineId = "M001"
    readings = @(
        @{ parameterName = "Temperature"; parameterValue = 91; unit = "°C" },
        @{ parameterName = "Pressure"; parameterValue = 10; unit = "bar" },
        @{ parameterName = "Vibration"; parameterValue = 6; unit = "mm/s" }
    )
} | Out-Null

Write-Host "Step 7: Close the maintenance ticket"
Invoke-Api -Method "PUT" -Path "/api/tickets/$($ticket.id)/status" -Token $adminToken -Body @{
    status = "CLOSED"
} | Out-Null
$m001 = Invoke-Api -Method "GET" -Path "/api/machines/M001" -Token $adminToken
Assert-True ($m001.isUnderMaintenance -eq $false) "M001 stayed under maintenance after closure."

Write-Host "Step 8: Verify operator readings succeed after closure"
Invoke-Api -Method "POST" -Path "/api/readings" -Token $operatorToken -Body @{
    machineId = "M001"
    readings = @(
        @{ parameterName = "Temperature"; parameterValue = 65; unit = "°C" },
        @{ parameterName = "Pressure"; parameterValue = 7; unit = "bar" },
        @{ parameterName = "Vibration"; parameterValue = 2; unit = "mm/s" }
    )
} | Out-Null

Write-Host "Step 9: Verify weekly failure trends include M001"
$weekTrend = Invoke-Api -Method "GET" -Path "/api/analytics/failure-trends?period=WEEK" -Token $adminToken
$m001Trend = $weekTrend | Where-Object { $_.machineId -eq "M001" } | Select-Object -First 1
Assert-True ($null -ne $m001Trend -and $m001Trend.criticalCount -ge 1) "M001 did not appear with a critical count."

Write-Host "Step 10: Verify maintenance predictions"
$predictions = Invoke-Api -Method "GET" -Path "/api/analytics/maintenance-predictions" -Token $adminToken
$timeBased = $predictions | Where-Object { $_.reason -eq "TIME_BASED" -or $_.reason -eq "BOTH" }
Assert-True ($timeBased.Count -ge 4) "Expected never-maintained machines to be flagged."

Write-Host "All API checks passed."
