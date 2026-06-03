# Pruebas de la API de clientes (equivalente a los curl del README.md)
# Requisito: la API debe estar en marcha -> mvn spring-boot:run

param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Continue"
$ClientesUrl = "$BaseUrl/api/clientes"

function Write-TestHeader {
    param([string]$Title, [string]$Method, [string]$Uri)
    Write-Host ""
    Write-Host "=== $Title ===" -ForegroundColor Cyan
    Write-Host "$Method $Uri" -ForegroundColor DarkGray
}

function Invoke-ApiTest {
    param(
        [string]$Title,
        [string]$Method = "GET",
        [string]$Uri,
        [string]$Body = $null,
        [int[]]$ExpectedStatus = @(200)
    )

    Write-TestHeader -Title $Title -Method $Method -Uri $Uri

    $params = @{
        Uri             = $Uri
        Method          = $Method
        UseBasicParsing = $true
    }

    if ($Body) {
        $params["ContentType"] = "application/json; charset=utf-8"
        $params["Body"] = $Body
    }

    $response = $null
    $statusCode = $null
    $content = $null

    if ($PSVersionTable.PSVersion.Major -ge 7) {
        $params["SkipHttpErrorCheck"] = $true
        $response = Invoke-WebRequest @params
        $statusCode = [int]$response.StatusCode
        $content = $response.Content
    }
    else {
        try {
            $response = Invoke-WebRequest @params
            $statusCode = [int]$response.StatusCode
            $content = $response.Content
        }
        catch {
            if ($_.Exception.Response) {
                $statusCode = [int]$_.Exception.Response.StatusCode
                $stream = $_.Exception.Response.GetResponseStream()
                if ($stream) {
                    $reader = New-Object System.IO.StreamReader($stream)
                    $content = $reader.ReadToEnd()
                    $reader.Close()
                }
            }
            else {
                Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
                return
            }
        }
    }

    $expected = ($ExpectedStatus -join ", ")
    $ok = $ExpectedStatus -contains $statusCode
    $color = if ($ok) { "Green" } else { "Red" }

    Write-Host "Status: $statusCode (esperado: $expected)" -ForegroundColor $color
    if ($content) {
        try {
            $json = $content | ConvertFrom-Json
            $json | ConvertTo-Json -Depth 10
        }
        catch {
            Write-Host $content
        }
    }
}

Write-Host "andbank-api-seed - pruebas API clientes" -ForegroundColor White
Write-Host "Base URL: $BaseUrl"
Write-Host "Asegurate de tener la API corriendo: mvn spring-boot:run"

# Casos exitosos
Invoke-ApiTest -Title "Listar clientes" -Uri $ClientesUrl
Invoke-ApiTest -Title "Obtener cliente por id" -Uri "$ClientesUrl/1"

$createBody = @{
    nombre    = "Ana"
    apellido  = "Lopez"
    email     = "ana.lopez@example.com"
    documento = "29111222"
} | ConvertTo-Json -Compress

Invoke-ApiTest -Title "Crear cliente" -Method POST -Uri $ClientesUrl -Body $createBody -ExpectedStatus @(201)

# Casos de error (GlobalExceptionHandler + validacion + negocio)
Invoke-ApiTest -Title "404 - cliente inexistente" -Uri "$ClientesUrl/999" -ExpectedStatus @(404)

$validationBody = '{"nombre":"","email":"no-es-mail"}'
Invoke-ApiTest -Title "400 - validacion del Request DTO" -Method POST -Uri $ClientesUrl -Body $validationBody -ExpectedStatus @(400)

$duplicateBody = @{
    nombre    = "Maria"
    apellido  = "Gonzalez"
    email     = "maria.gonzalez@example.com"
    documento = "99999999"
} | ConvertTo-Json -Compress

Invoke-ApiTest -Title "409 - email duplicado (regla de negocio)" -Method POST -Uri $ClientesUrl -Body $duplicateBody -ExpectedStatus @(409)

Write-Host ""
Write-Host "Pruebas finalizadas." -ForegroundColor White
