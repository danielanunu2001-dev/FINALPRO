#!/bin/bash

# Script de démarrage Docker pour VoyageConnect

set -e

echo "🚀 Démarrage de VoyageConnect avec Docker..."

# Vérifier si Docker est installé
if ! command -v docker &> /dev/null; then
    echo "❌ Docker n'est pas installé"
    exit 1
fi

# Vérifier si Docker Compose est installé
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose n'est pas installé"
    exit 1
fi

# Créer les réseaux Docker si nécessaire
echo "📡 Création des réseaux Docker..."
docker network create voyageconnect-network 2>/dev/null || true

# Variables d'environnement
export COMPOSE_PROJECT_NAME=voyageconnect

# Menu de sélection
echo "📋 Sélectionnez l'environnement:"
echo "1) Développement"
echo "2) Production"
echo "3) Monitoring (Production + Grafana/Prometheus)"
read -p "Votre choix (1-3): " choice

case $choice in
    1)
        echo "🔧 Démarrage en mode développement..."
        docker-compose -f docker-compose.dev.yml up -d
        echo "✅ Environnement de développement démarré"
        echo "🌐 Application: http://localhost:8080"
        echo "📊 MailHog: http://localhost:8025"
        echo "🗄️  pgAdmin: http://localhost:5050"
        echo "🔴 Redis Commander: http://localhost:8081"
        ;;
    2)
        echo "🏭 Démarrage en mode production..."
        docker-compose up -d
        echo "✅ Environnement de production démarré"
        echo "🌐 Application: http://localhost:8080"
        echo "📊 Monitoring: http://localhost:9090 (Prometheus)"
        ;;
    3)
        echo "📈 Démarrage avec monitoring..."
        docker-compose --profile monitoring up -d
        echo "✅ Environnement avec monitoring démarré"
        echo "🌐 Application: http://localhost:8080"
        echo "📊 Prometheus: http://localhost:9090"
        echo "📈 Grafana: http://localhost:3000 (admin/admin123)"
        ;;
    *)
        echo "❌ Choix invalide"
        exit 1
        ;;
esac

echo "⏳ Attente du démarrage des services..."
sleep 30

# Vérifier l'état des services
echo "📊 État des services:"
docker-compose ps

# Afficher les logs de l'application
echo "📋 Logs de l'application (Ctrl+C pour arrêter):"
docker-compose logs -f app
