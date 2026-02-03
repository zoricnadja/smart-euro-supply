$config = Get-Content -Raw -Path "config.json" | ConvertFrom-Json

foreach ($warehouse in $config.warehouses) {
    $id = $warehouse.warehouse_id
    Write-Host "Starting simulator for warehouse ID: $id" -ForegroundColor Cyan

    Start-Process go -ArgumentList "run main.go -warehouse $id"
}