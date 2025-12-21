# Fix Java PATH to prioritize JDK 17
# This script updates the system PATH to ensure JDK 17 comes before other Java installations

Write-Host "Fixing Java PATH priority..." -ForegroundColor Green

# Get current system PATH
$currentPath = [Environment]::GetEnvironmentVariable("PATH", "Machine")
$currentUserPath = [Environment]::GetEnvironmentVariable("PATH", "User")

# JDK 17 path
$jdk17Path = "$env:JAVA_HOME\bin"

Write-Host "Current JAVA_HOME: $env:JAVA_HOME" -ForegroundColor Yellow
Write-Host "JDK 17 Path: $jdk17Path" -ForegroundColor Yellow

# Check if JDK 17 path is already in PATH
if ($currentPath -like "*$jdk17Path*" -or $currentUserPath -like "*$jdk17Path*") {
    Write-Host "JDK 17 path already exists in PATH" -ForegroundColor Yellow
} else {
    Write-Host "Adding JDK 17 path to user PATH..." -ForegroundColor Green
    $newUserPath = "$jdk17Path;$currentUserPath"
    [Environment]::SetEnvironmentVariable("PATH", $newUserPath, "User")
}

# Remove conflicting Java paths from user PATH if they exist
$pathsToRemove = @(
    "C:\Program Files\Eclipse Foundation\jdk-16.0.2.7-hotspot\bin",
    "C:\Program Files (x86)\Common Files\Oracle\Java\javapath"
)

$updatedUserPath = $currentUserPath
foreach ($pathToRemove in $pathsToRemove) {
    if ($updatedUserPath -like "*$pathToRemove*") {
        Write-Host "Removing conflicting path: $pathToRemove" -ForegroundColor Red
        $updatedUserPath = $updatedUserPath -replace [regex]::Escape("$pathToRemove;"), ""
        $updatedUserPath = $updatedUserPath -replace [regex]::Escape(";$pathToRemove"), ""
        $updatedUserPath = $updatedUserPath -replace [regex]::Escape("$pathToRemove"), ""
    }
}

# Add JDK 17 to the beginning if not already there
if ($updatedUserPath -notlike "$jdk17Path;*") {
    $updatedUserPath = "$jdk17Path;$updatedUserPath"
}

# Update user PATH
[Environment]::SetEnvironmentVariable("PATH", $updatedUserPath, "User")

Write-Host "PATH updated successfully!" -ForegroundColor Green
Write-Host "Please restart your PowerShell session or reboot to apply changes system-wide." -ForegroundColor Yellow

# Show current java version for verification
Write-Host "`nCurrent Java version in this session:" -ForegroundColor Cyan
java -version