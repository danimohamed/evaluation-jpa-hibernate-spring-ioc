@echo off
REM Evaluation runner - Spring 5.3 + Hibernate 5.6 + MySQL (docker container on localhost:3307)
setlocal
cd /d "%~dp0"
mvn -q -B package -DskipTests
if errorlevel 1 exit /b 1
java -cp "target\classes;target\lib\*" ma.projet.MainApp
endlocal
