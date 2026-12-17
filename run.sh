#!/usr/bin/env bash
set -euo pipefail

echo "========================================================"
echo "  AlloTech - Lancement de l'application desktop"
echo "========================================================"

if [ ! -f "config.properties" ]; then
    echo "[INFO] Fichier config.properties introuvable. Execution de ./setup_db.sh..."
    chmod +x ./setup_db.sh
    ./setup_db.sh
fi

mvn javafx:run
