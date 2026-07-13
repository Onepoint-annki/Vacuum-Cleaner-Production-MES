$OutputEncoding = [Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
param(
    [string]$Url = "http://127.0.0.1:5173",
    [int]$TimeoutSeconds = 120
)

$deadline = (Get-Date).AddSeconds($TimeoutSeconds)
while ((Get-Date) -lt $deadline) {
    try {
        $response = Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec 2
        if ($response.StatusCode -ge 200 -and $response.StatusCode -lt 500) {
            Start-Process $Url
            exit 0
        }
    } catch {
        Start-Sleep -Seconds 1
    }
}

Write-Host "Frontend did not respond within $TimeoutSeconds seconds: $Url"
Write-Host "Please open it manually after the frontend window shows Local: $Url"
exit 1