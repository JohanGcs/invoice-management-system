# -----------------------------------------------------------------------------
# Script de construccion del Sistema de Facturacion (Windows PowerShell).
#
#   .\construir.ps1              Compila, ejecuta las pruebas y genera dist\
#   .\construir.ps1 -SinPruebas  Omite las pruebas
#
# Requiere JDK 17 o superior en el PATH (javac, java y jar).
# (El archivo se mantiene en ASCII para que Windows PowerShell 5.1 lo lea bien.)
# -----------------------------------------------------------------------------
param([switch]$SinPruebas)

$ErrorActionPreference = 'Stop'
Set-Location -Path $PSScriptRoot

$clases = 'build\classes'
$pruebas = 'build\test'
$lint = '-Xlint:all,-serial,-this-escape'

function Paso($texto) { Write-Host "`n==> $texto" -ForegroundColor Cyan }

Paso 'Limpiando compilaciones anteriores'
if (Test-Path build) { Remove-Item -Recurse -Force build }

Paso 'Compilando el codigo fuente'
$fuentes = (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
javac -encoding UTF-8 --release 17 $lint -d $clases $fuentes
if ($LASTEXITCODE -ne 0) { throw 'Fallo la compilacion.' }

if (-not $SinPruebas) {
    Paso 'Compilando y ejecutando las pruebas'
    $fuentesPrueba = (Get-ChildItem -Recurse -Filter *.java -Path test).FullName
    javac -encoding UTF-8 --release 17 $lint -cp $clases -d $pruebas $fuentesPrueba
    if ($LASTEXITCODE -ne 0) { throw 'Fallo la compilacion de las pruebas.' }
    java '-Dstdout.encoding=UTF-8' -cp "$clases;$pruebas" prueba.EjecutarPruebas
    if ($LASTEXITCODE -ne 0) { throw 'Hay pruebas que fallan.' }
}

Paso 'Generando dist\Facturacion.jar'
# 'jar' no siempre esta en el PATH (el instalador de Oracle solo expone java y
# javac). Si falta, se busca en JAVA_HOME o en la instalacion del java activo.
$jar = (Get-Command jar -ErrorAction SilentlyContinue).Source
if (-not $jar -and $env:JAVA_HOME) { $jar = Join-Path $env:JAVA_HOME 'bin\jar.exe' }
if (-not $jar -or -not (Test-Path $jar)) {
    $ErrorActionPreference = 'Continue'   # java escribe estos datos en stderr
    $javaHome = (java -XshowSettings:properties -version 2>&1 | Out-String -Stream |
            Select-String 'java.home' | Select-Object -First 1).Line.Split('=')[1].Trim()
    $ErrorActionPreference = 'Stop'
    $jar = Join-Path $javaHome 'bin\jar.exe'
}
New-Item -ItemType Directory -Force -Path dist | Out-Null
& $jar --create --file dist\Facturacion.jar --main-class principal.Aplicacion -C $clases .
if ($LASTEXITCODE -ne 0) { throw 'No se pudo generar el JAR.' }

Write-Host "`nListo. Ejecuta dist\Facturacion.bat o: java -jar dist\Facturacion.jar" -ForegroundColor Green
