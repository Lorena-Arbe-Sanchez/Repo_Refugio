# ==========================================
# DESPLIEGUE - REFUGIO HUELLAS FELICES
# ==========================================

$ErrorActionPreference = "Stop"

# ------------------------------------------
# FUNCIONES AUXILIARES
# ------------------------------------------

# Comprueba si una version de Java es igual o superior a Java 20
function Test-VersionJava {
    param (
        [string]$RutaJava
    )

    if (-not (Test-Path $RutaJava)) {
        return $false
    }

    # java -version escribe su resultado en stderr
    $errorAnterior = $ErrorActionPreference
    $ErrorActionPreference = "Continue"

    try {
        $version = (& $RutaJava -version 2>&1 | Out-String)
    }
    finally {
        $ErrorActionPreference = $errorAnterior
    }

    if ($version -match 'version "(\d+)') {
        return ([int]$Matches[1] -ge 20)
    }

    return $false
}


# Ejecuta Maven y comprueba su codigo de salida
function Ejecutar-Maven {
    param (
        [string[]]$Argumentos,
        [string]$MensajeError
    )

    $errorAnterior = $ErrorActionPreference
    $ErrorActionPreference = "Continue"

    try {
        & $script:rutaMaven @Argumentos
        $codigoSalida = $LASTEXITCODE
    }
    finally {
        $ErrorActionPreference = $errorAnterior
    }

    if ($codigoSalida -ne 0) {
        throw $MensajeError
    }
}


# Comprueba si MongoDB acepta conexiones en localhost:27017
function Test-MongoDB {
    return (Test-NetConnection `
        -ComputerName "127.0.0.1" `
        -Port 27017 `
        -InformationLevel Quiet `
        -WarningAction SilentlyContinue)
}


# ------------------------------------------
# INICIO
# ------------------------------------------

Write-Host ""
Write-Host "==========================================" -ForegroundColor Green
Write-Host "   REFUGIO HUELLAS FELICES" -ForegroundColor Green
Write-Host "   Puesta en marcha de la aplicacion"
Write-Host "==========================================" -ForegroundColor Green
Write-Host ""

# Trabajar siempre desde la carpeta donde esta este script
Set-Location $PSScriptRoot


try {

    # ==========================================
    # 1. COMPROBAR JAVA
    # ==========================================

    Write-Host "[1/5] Comprobando Java..."

    $javaCandidatos = @()

    # Primero buscar Java en el PATH del sistema
    $javaPath = Get-Command java.exe -ErrorAction SilentlyContinue

    if ($null -ne $javaPath) {
        $javaCandidatos += $javaPath.Source
    }

    # Buscar tambien en las ubicaciones habituales de Windows
    $rutasJava = @(
        "C:\Program Files\Java\*\bin\java.exe",
        "C:\Program Files\Eclipse Adoptium\*\bin\java.exe",
        "C:\Program Files\Microsoft\*\bin\java.exe"
    )

    foreach ($ruta in $rutasJava) {
        $javaCandidatos += Get-ChildItem -Path $ruta -File -ErrorAction SilentlyContinue |
            Select-Object -ExpandProperty FullName
    }

    # Busqueda adicional en la carpeta .jdks de IntelliJ
    # Esto permite localizar la instalacion de Java de tu portatil
    $carpetaJdks = Join-Path $env:USERPROFILE ".jdks"

    if (Test-Path $carpetaJdks) {
        $javaCandidatos += Get-ChildItem -Path $carpetaJdks `
            -Filter "java.exe" -Recurse -File -ErrorAction SilentlyContinue |
            Select-Object -ExpandProperty FullName
    }

    # Elegir la primera instalacion compatible encontrada
    $rutaJava = $null

    foreach ($candidato in ($javaCandidatos | Select-Object -Unique)) {
        if (Test-VersionJava -RutaJava $candidato) {
            $rutaJava = $candidato
            break
        }
    }

    if (-not $rutaJava) {
        throw "No se ha encontrado Java 20 o superior. Instala un JDK compatible."
    }

    # Configurar JAVA_HOME y PATH para que Maven utilice el Java encontrado
    $env:JAVA_HOME = Split-Path (Split-Path $rutaJava -Parent) -Parent
    $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

    Write-Host "Java encontrado: $rutaJava" -ForegroundColor Green


    # ==========================================
    # 2. COMPROBAR MAVEN
    # ==========================================

    Write-Host ""
    Write-Host "[2/5] Comprobando Maven..."

    $script:rutaMaven = $null

    # OPCION 1: Maven Wrapper incluido en el repositorio
    # Es la opcion recomendada porque no depende de tener Maven instalado
    $mavenWrapper = Join-Path $PSScriptRoot "mvnw.cmd"
    $wrapperProperties = Join-Path $PSScriptRoot ".mvn\wrapper\maven-wrapper.properties"

    if ((Test-Path $mavenWrapper) -and (Test-Path $wrapperProperties)) {
        $script:rutaMaven = $mavenWrapper
        Write-Host "Utilizando Maven Wrapper del proyecto."
    }

    # OPCION 2: Maven instalado y configurado en el PATH
    if (-not $script:rutaMaven) {
        $mavenPath = Get-Command mvn.cmd -ErrorAction SilentlyContinue

        if ($null -ne $mavenPath) {
            $script:rutaMaven = $mavenPath.Source
            Write-Host "Utilizando Maven del sistema."
        }
    }

    # OPCION 3: Buscar Maven en la instalacion de IntelliJ
    # Es el recurso de respaldo para tu ordenador
    if (-not $script:rutaMaven) {

        $rutasMaven = @(
            "$env:LOCALAPPDATA\Programs\IntelliJ IDEA\plugins\maven-plugin\lib\maven3\bin\mvn.cmd",
            "$env:LOCALAPPDATA\Programs\IntelliJ IDEA Community Edition\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
        )

        # Buscar tambien posibles instalaciones con otros nombres o versiones
        $rutasMaven += Get-ChildItem `
            -Path "$env:LOCALAPPDATA\Programs\IntelliJ IDEA*\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" `
            -File -ErrorAction SilentlyContinue |
            Select-Object -ExpandProperty FullName

        foreach ($ruta in $rutasMaven) {
            if (Test-Path $ruta) {
                $script:rutaMaven = $ruta
                break
            }
        }

        if ($script:rutaMaven) {
            Write-Host "Utilizando Maven de IntelliJ."
        }
    }

    if (-not $script:rutaMaven) {
        throw "No se ha encontrado Maven. Comprueba que Maven Wrapper esta incluido en el proyecto."
    }

    Write-Host "Maven encontrado: $script:rutaMaven" -ForegroundColor Green


    # ==========================================
    # 3. COMPROBAR MONGODB
    # ==========================================

    Write-Host ""
    Write-Host "[3/5] Comprobando MongoDB..."

    # Primero comprobar si ya hay una instancia funcionando.
    # Asi no es necesario conocer donde esta instalado MongoDB.
    $conexionDisponible = Test-MongoDB

    if (-not $conexionDisponible) {

        # Si no responde, intentar arrancar el servicio habitual de Windows
        $servicio = Get-Service -Name "MongoDB" -ErrorAction SilentlyContinue

        if ($null -eq $servicio) {
            throw "MongoDB no esta disponible. Instala MongoDB o inicia su servicio."
        }

        if ($servicio.Status -ne "Running") {

            Write-Host "Iniciando el servicio MongoDB..."

            try {
                Start-Service -Name "MongoDB"
            }
            catch {
                throw "No se ha podido iniciar MongoDB. Comprueba los permisos de Windows."
            }
        }

        # Esperar hasta 30 segundos a que MongoDB acepte conexiones
        for ($i = 0; $i -lt 30; $i++) {

            if (Test-MongoDB) {
                $conexionDisponible = $true
                break
            }

            Start-Sleep -Seconds 1
        }
    }

    if (-not $conexionDisponible) {
        throw "MongoDB no responde en el puerto 27017."
    }

    Write-Host "MongoDB esta funcionando." -ForegroundColor Green


    # ==========================================
    # 4. INICIALIZAR LA BASE DE DATOS
    # ==========================================

    Write-Host ""
    Write-Host "[4/5] Inicializando la base de datos..."

    # Ejecutar la clase que crea los indices e inserta los datos iniciales
    # Maven utiliza las dependencias del proyecto gracias al pom.xml
    $argumentosInicializacion = @(
        "-B",
        "-DskipTests",
        "org.codehaus.mojo:exec-maven-plugin:3.5.0:java",
        "-Dexec.mainClass=org.egibide.utils.InsertarDatosIniciales",
        "-Dexec.classpathScope=runtime"
    )

    Ejecutar-Maven `
        -Argumentos $argumentosInicializacion `
        -MensajeError "Ha fallado la inicializacion de la base de datos."

    Write-Host "Base de datos preparada." -ForegroundColor Green


    # ==========================================
    # 5. ARRANCAR LA INTERFAZ JAVAFX
    # ==========================================

    Write-Host ""
    Write-Host "[5/5] Iniciando la aplicacion..."

    Ejecutar-Maven `
        -Argumentos @("-B", "javafx:run") `
        -MensajeError "No se ha podido iniciar la aplicacion."

    Write-Host ""
    Write-Host "Aplicacion finalizada." -ForegroundColor Green

}
catch {

    Write-Host ""
    Write-Host "==========================================" -ForegroundColor Red
    Write-Host " ERROR EN LA PUESTA EN MARCHA" -ForegroundColor Red
    Write-Host "==========================================" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red

    exit 1
}