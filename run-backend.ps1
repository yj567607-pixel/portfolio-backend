# Set Java 17 for this session
$javaHomeCandidates = @(
    "C:\Program Files\Eclipse Adoptium\jdk-17.0.10-hotspot",
    "C:\Program Files\Eclipse Adoptium\jdk-17-hotspot",
    "C:\Program Files\Java\jdk-17",
    "C:\Users\DELL\AppData\Local\Programs\Eclipse Adoptium\jdk-25\jdk-25.0.2"
)

$resolvedJavaHome = $javaHomeCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $resolvedJavaHome) {
    $resolvedJavaHome = "C:\Users\DELL\AppData\Local\Programs\Eclipse Adoptium\jdk-25\jdk-25.0.2"
}

$env:JAVA_HOME = $resolvedJavaHome
$env:PATH = "$env:JAVA_HOME\bin;" + $env:PATH

# Load variables from .env file
Get-Content .env | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]*)\s*=\s*(.*)\s*$') {
        $name = $matches[1].Trim()
        $value = $matches[2].Trim()
        if ($name -and $value) {
            [System.Environment]::SetEnvironmentVariable($name, $value, "Process")
        }
    }
}

Write-Host "Java 17-compatible setup selected and .env loaded. Starting backend..." -ForegroundColor Green
Write-Host "DEBUG - Mongo URI: $env:MONGODB_URI" -ForegroundColor Yellow

# Run the backend
mvn spring-boot:run