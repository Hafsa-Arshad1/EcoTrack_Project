if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
  Write-Host "Maven is not installed or not on PATH."
  Write-Host "Install Maven 3.9+ then run: mvn javafx:run"
  exit 1
}

mvn javafx:run

