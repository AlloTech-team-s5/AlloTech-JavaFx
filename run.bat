@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

echo ========================================================
echo   AlloTech - Lancement de l'application desktop
echo ========================================================

if not exist "config.properties" (
    echo [INFO] Fichier config.properties introuvable.
    echo Lancement de la configuration initiale ^(setup_db.bat^)...
    call "%~dp0setup_db.bat"
    if not exist "config.properties" (
        echo [ERREUR] Configuration annulee ou echouee.
        pause
        exit /b 1
    )
)

REM --- Localiser Maven ---
set "MVN_CMD="
where mvn >nul 2>nul
if not errorlevel 1 (
    set "MVN_CMD=mvn"
)
if not defined MVN_CMD (
    for /d %%M in ("C:\maven\apache-maven-*") do (
        if exist "%%~M\bin\mvn.cmd" if not defined MVN_CMD set "MVN_CMD=%%~M\bin\mvn.cmd"
    )
)
if not defined MVN_CMD (
    for /d %%M in ("C:\Program Files\Apache\maven*" "C:\apache-maven-*") do (
        if exist "%%~M\bin\mvn.cmd" if not defined MVN_CMD set "MVN_CMD=%%~M\bin\mvn.cmd"
    )
)

if not defined MVN_CMD (
    echo [ERREUR] Maven ^(mvn^) introuvable. Installez Maven 3.9+ et ajoutez-le au PATH.
    pause
    exit /b 1
)

echo [INFO] Lancement de AlloTech avec JavaFX...
call "%MVN_CMD%" javafx:run
if errorlevel 1 (
    echo.
    echo [ERREUR] Le lancement a echoue. Verifiez JDK 23+ ^(Temurin 25^), Maven 3.9+ et MySQL.
    pause
    exit /b 1
)
