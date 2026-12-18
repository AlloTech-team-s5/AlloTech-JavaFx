@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

echo ========================================================
echo   AlloTech - Configuration de la base de donnees MySQL
echo ========================================================
echo.

REM --- 1. Localiser mysql.exe automatiquement ---
set "MYSQL_EXE="
where mysql >nul 2>nul
if not errorlevel 1 (
    set "MYSQL_EXE=mysql"
)
if not defined MYSQL_EXE (
    for %%D in (
        "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
        "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"
        "C:\Program Files\MySQL\MySQL Server 9.0\bin\mysql.exe"
        "C:\Program Files\MySQL\MySQL Server 9.1\bin\mysql.exe"
        "C:\Program Files\MySQL\MySQL Server 9.2\bin\mysql.exe"
        "C:\xampp\mysql\bin\mysql.exe"
        "C:\laragon\bin\mysql\mysql-8.0.30-winx64\bin\mysql.exe"
    ) do (
        if exist %%D if not defined MYSQL_EXE set "MYSQL_EXE=%%~D"
    )
)
if not defined MYSQL_EXE (
    for /d %%W in ("C:\wamp64\bin\mysql\mysql*") do (
        if exist "%%~W\bin\mysql.exe" if not defined MYSQL_EXE set "MYSQL_EXE=%%~W\bin\mysql.exe"
    )
)
if not defined MYSQL_EXE (
    for /d %%L in ("C:\laragon\bin\mysql\mysql*") do (
        if exist "%%~L\bin\mysql.exe" if not defined MYSQL_EXE set "MYSQL_EXE=%%~L\bin\mysql.exe"
    )
)

if not defined MYSQL_EXE (
    echo [ERREUR] Client 'mysql.exe' introuvable dans PATH ni dans les dossiers standards.
    echo Installez MySQL Server 8.0+ ou ajoutez son dossier bin au PATH Windows.
    pause
    exit /b 1
)

echo [INFO] Client MySQL detecte : "%MYSQL_EXE%"
echo.

set /p DB_USER="Utilisateur MySQL [root] : "
if "%DB_USER%"=="" set "DB_USER=root"

set /p DB_PASS="Mot de passe MySQL (laisser vide si aucun) : "

echo.
echo [1/2] Creation de la base de donnees et chargement des donnees de test...
if "%DB_PASS%"=="" (
    "%MYSQL_EXE%" -u %DB_USER% --default-character-set=utf8mb4 -e "source database/schema.sql; source database/data.sql;"
) else (
    "%MYSQL_EXE%" -u %DB_USER% -p%DB_PASS% --default-character-set=utf8mb4 -e "source database/schema.sql; source database/data.sql;"
)

if errorlevel 1 (
    echo.
    echo [ERREUR] Impossible d'executer les scripts SQL.
    echo Verifiez que le service MySQL Server est demarre et que les identifiants sont corrects.
    pause
    exit /b 1
)

echo [2/2] Generation du fichier config.properties...
(
echo # Configuration locale AlloTech ^(generee par setup_db.bat^)
echo db.url=jdbc:mysql://localhost:3306/allotech?sslMode=DISABLED^&allowPublicKeyRetrieval=true^&characterEncoding=UTF-8^&serverTimezone=Africa/Casablanca
echo db.user=%DB_USER%
echo db.password=%DB_PASS%
echo.
echo # Regles des demandes ^(RG6, RG7^)
echo demande.limite.par.probleme.par.jour=3
echo demande.expiration.heures=48
echo.
echo # Dossier technicien ^(RG3, RG18^)
echo technicien.soumissions.max=3
echo.
echo # Abonnement ^(RG4^)
echo abonnement.essai.jours=30
echo.
echo # Notifications ^(RF39^)
echo notification.intervalle.secondes=5
echo.
echo # Fichiers deposes ^(photos, CV, CIN^)
echo stockage.dossier=uploads
) > config.properties

echo.
echo [OK] Base de donnees 'allotech' prete et config.properties genere !
echo Vous pouvez maintenant lancer l'application avec : run.bat
pause
