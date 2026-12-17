#!/usr/bin/env bash
set -euo pipefail

echo "========================================================"
echo "  AlloTech - Configuration de la base de donnees MySQL"
echo "========================================================"
echo

if ! command -v mysql >/dev/null 2>&1; then
    echo "[ERREUR] Commande 'mysql' introuvable. Installez MySQL 8.0+."
    exit 1
fi

read -r -p "Utilisateur MySQL [root] : " DB_USER
DB_USER="${DB_USER:-root}"

read -r -s -p "Mot de passe MySQL (laisser vide si aucun) : " DB_PASS
echo

echo "[1/2] Creation de la base de donnees et chargement des donnees de test..."
if [ -z "$DB_PASS" ]; then
    mysql -u "$DB_USER" --default-character-set=utf8mb4 -e "source database/schema.sql; source database/data.sql;"
else
    MYSQL_PWD="$DB_PASS" mysql -u "$DB_USER" --default-character-set=utf8mb4 -e "source database/schema.sql; source database/data.sql;"
fi

echo "[2/2] Generation du fichier config.properties..."
cat > config.properties <<EOF
# Configuration locale AlloTech (generee par setup_db.sh)
db.url=jdbc:mysql://localhost:3306/allotech?sslMode=DISABLED&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&serverTimezone=Africa/Casablanca
db.user=${DB_USER}
db.password=${DB_PASS}

# Regles des demandes (RG6, RG7)
demande.limite.par.probleme.par.jour=3
demande.expiration.heures=48

# Dossier technicien (RG3, RG18)
technicien.soumissions.max=3

# Abonnement (RG4)
abonnement.essai.jours=30

# Notifications (RF39)
notification.intervalle.secondes=5

# Fichiers deposes (photos, CV, CIN)
stockage.dossier=uploads
EOF

echo "[OK] Base de donnees 'allotech' prete et config.properties genere !"
echo "Lancez maintenant : ./run.sh"
