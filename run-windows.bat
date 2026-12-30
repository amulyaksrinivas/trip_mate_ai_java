@echo off
setlocal
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven was not found. Install Apache Maven and ensure mvn is on PATH.
  echo Then run: mvn -version
  pause
  exit /b 1
)
mvn spring-boot:run
pause
