@echo off
where mvn >nul 2>&1
if errorlevel 1 (
  echo Maven is not installed or not on PATH.
  echo Install Maven 3.9+ then run: mvn javafx:run
  exit /b 1
)
mvn javafx:run

