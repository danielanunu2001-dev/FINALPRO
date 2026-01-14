#!/bin/bash

# Script d'arrêt Docker pour VoyageConnect

set -e

echo "🛑 Arrêt de VoyageConnect..."

# Variables d'environnement
export COMPOSE_PROJECT_NAME=voyageconnect

# Arrêter tous les services
echo "📦 Arrêt des conteneurs..."
docker-compose down --remove-orphans

# Arrêter les services avec monitoring
echo "📈 Arrêt des services de monitoring..."
docker-compose --profile monitoring down --remove-orphans

# Arrêter les services de développement
echo "🔧 Arrêt des services de développement..."
docker-compose -f docker-compose.dev.yml down --remove-orphans

# Supprimer les volumes (optionnel)
read -p "❓ Supprimer les volumes de données? (o/N): " remove_volumes
if [[ $remove_volumes =~ ^[Oo]$ ]]; then
    echo "🗑️  Suppression des volumes..."
    docker-compose down -v
    docker-compose --profile monitoring down -v
    docker-compose -f docker-compose.dev.yml down -v
    echo "✅ Volumes supprimés"
fi

# Supprimer les images (optionnel)
read -p "❓ Supprimer les images Docker? (o/N): " remove_images
if [[ $remove_images =~ ^[Oo]$ ]]; then
    echo "🗑️  Suppression des images..."
    docker-compose down --rmi all
    docker-compose --profile monitoring down --rmi all
    docker-compose -f docker-compose.dev.yml down --rmi all
    echo "✅ Images supprimées"
fi

# Nettoyer les ressources non utilisées
echo "🧹 Nettoyage des ressources Docker..."
docker system prune -f

echo "✅ VoyageConnect arrêté avec succès"
