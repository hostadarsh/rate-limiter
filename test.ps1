Write-Host "=== Rate Limiter Quick Test ==="
Write-Host ""

$success = 0
$blocked = 0

for ($i = 1; $i -le 12; $i++) {

    $status = curl.exe -s -o nul -w "%{http_code}" `
        http://localhost:8080/gateway/health

    if ($status -eq "200") {
        Write-Host "Request $i : Allowed (200)"
        $success++
    }
    elseif ($status -eq "429") {
        Write-Host "Request $i : Blocked (429)"
        $blocked++
    }
    else {
        Write-Host "Request $i : Status ($status)"
    }
}

Write-Host ""
Write-Host "=== Summary ==="
Write-Host "Successful requests: $success"
Write-Host "Blocked requests: $blocked"

