# Load the Neon URL from the local .env into this PowerShell process.
$envFile = Join-Path (Split-Path -Parent $PSScriptRoot) '.env'
if (-not (Test-Path -LiteralPath $envFile)) {
    throw 'Copy .env.example to .env and paste your Neon connection string first.'
}

$line = Get-Content -LiteralPath $envFile | Where-Object { $_ -match '^export DATABASE_URL=' } | Select-Object -First 1
if (-not $line) {
    throw 'The .env file needs an export DATABASE_URL= line.'
}

$quotedUrl = $line.Substring('export DATABASE_URL='.Length).Trim()
if ($quotedUrl.Length -lt 2 -or $quotedUrl[0] -ne $quotedUrl[-1] -or
        ($quotedUrl[0] -ne "'" -and $quotedUrl[0] -ne '"')) {
    throw 'Keep the Neon connection string inside matching single or double quotes.'
}

$uri = [Uri]$quotedUrl.Substring(1, $quotedUrl.Length - 2)
if ($uri.Scheme -ne 'postgresql' -or -not $uri.Host -or -not $uri.UserInfo) {
    throw 'DATABASE_URL must be the full postgresql:// connection string from Neon.'
}

$separator = $uri.UserInfo.IndexOf(':')
if ($separator -lt 1) {
    throw 'The Neon connection string must contain a role and password.'
}

$env:DB_URL = 'jdbc:postgresql://' + $uri.Authority + $uri.PathAndQuery
$env:DB_USER = [Uri]::UnescapeDataString($uri.UserInfo.Substring(0, $separator))
$env:DB_PASSWORD = [Uri]::UnescapeDataString($uri.UserInfo.Substring($separator + 1))
$env:FLYWAY_URL = $env:DB_URL
$env:FLYWAY_USER = $env:DB_USER
$env:FLYWAY_PASSWORD = $env:DB_PASSWORD
