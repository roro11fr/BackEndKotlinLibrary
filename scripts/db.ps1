<#
Usage:
  ./scripts/db.ps1 up         # pornește db (+ pgadmin dacă există în YAML)
  ./scripts/db.ps1 down       # oprește stack-ul
  ./scripts/db.ps1 logs       # loguri Postgres
  ./scripts/db.ps1 psql       # deschide psql în container
  ./scripts/db.ps1 backup     # salvează dump în ./backups
  ./scripts/db.ps1 restore .\backups\backup-appdb-YYYYMMDD-HHMMSS.sql
#>

param(
    [Parameter(Position=0)]
    [ValidateSet("up","down","logs","psql","backup","restore")]
    [string]$cmd = "up",
    [string]$file
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$composeFile = "docker-compose.postgres.yml"
$pgContainer = "demo_postgres"
$pgadminContainer = "demo_pgadmin"

function Compose {
    param([Parameter(ValueFromRemainingArguments=$true)][string[]]$args)
    docker compose -f $composeFile @args
    if ($LASTEXITCODE -ne 0) { throw "docker compose failed." }
}

function Compose-Services {
    (docker compose -f $composeFile config --services) -split "`n" | ForEach-Object { $_.Trim() } | Where-Object { $_ }
}

function Service-Exists {
    param([string]$name)
    return (Compose-Services | Where-Object { $_ -eq $name }) -ne $null
}

function Wait-Healthy {
    Write-Host "Waiting for Postgres to be healthy..." -ForegroundColor Cyan
    for ($i=0; $i -lt 60; $i++) {
        $status = (docker inspect $pgContainer --format '{{.State.Health.Status}}' 2>$null).Trim()
        if ($status -eq "healthy") { Write-Host "DB is healthy." -ForegroundColor Green; return }
        Start-Sleep -Seconds 1
    }
    Write-Warning "DB not healthy in time; continuing anyway."
}

switch ($cmd) {
    "up" {
        # construiește lista de servicii dinamic
        $services = @("db")
        if (Service-Exists "pgadmin") { $services += "pgadmin" }

        Compose up -d @services
        Wait-Healthy

        Write-Host "Postgres disponibil @ jdbc:postgresql://localhost:5432/appdb (user=robert, pass=secret123)" -ForegroundColor Yellow
        if ($services -contains "pgadmin") {
            Write-Host "pgAdmin: http://localhost:5050  (admin@local / admin)" -ForegroundColor Yellow
        } else {
            Write-Host "Folosești DBeaver → conectează-te la localhost:5432, DB appdb, user app, pass secret." -ForegroundColor Yellow
        }
    }

    "down"   { Compose down }
    "logs"   { docker logs -f $pgContainer }
    "psql"   { docker exec -it $pgContainer psql -U app -d appdb }

    "backup" {
        if (!(Test-Path "backups")) { New-Item -ItemType Directory "backups" | Out-Null }
        $ts = Get-Date -Format "yyyyMMdd-HHmmss"
        $out = "backups/backup-appdb-$ts.sql"
        Write-Host "Creating $out ..." -ForegroundColor Yellow
        docker exec $pgContainer pg_dump -U app -d appdb > $out
        Write-Host "Done." -ForegroundColor Green
    }

    "restore" {
        if (-not $file) { throw "Provide a dump file: ./scripts/db.ps1 restore .\backups\backup-appdb-YYYYMMDD-HHMMSS.sql" }
        if (!(Test-Path $file)) { throw "File not found: $file" }
        Write-Host "Restoring $file ..." -ForegroundColor Yellow
        Get-Content -Raw $file | docker exec -i $pgContainer psql -U app -d appdb
        Write-Host "Done." -ForegroundColor Green
    }
}
