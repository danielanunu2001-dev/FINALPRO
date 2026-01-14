#!/bin/bash

# Script pour afficher les logs Docker de VoyageConnect

set -e

echo "📋 Logs de VoyageConnect"

# Variables d'environnement
export COMPOSE_PROJECT_NAME=voyageconnect

# Menu de sélection
echo "📋 Sélectionnez le service à surveiller:"
echo "1) Application principale"
echo "2) Base de données PostgreSQL"
echo "3) Redis"
echo "4) Nginx"
echo "5) Prometheus"
echo "6) Grafana"
echo "7) MailHog (développement)"
echo "8) Tous les services"
echo "9) Logs récents (dernières 100 lignes)"
read -p "Votre choix (1-9): " choice

case $choice in
    1)
        echo "📱 Logs de l'application..."
        docker-compose logs -f app
        ;;
    2)
        echo "🗄️  Logs de PostgreSQL..."
        docker-compose logs -f postgres
        ;;
    3)
        echo "🔴 Logs de Redis..."
        docker-compose logs -f redis
        ;;
    4)
        echo "🌐 Logs de Nginx..."
        docker-compose logs -f nginx
        ;;
    5)
        echo "📊 Logs de Prometheus..."
        docker-compose --profile monitoring logs -f prometheus
        ;;
    6)
        echo "📈 Logs de Grafana..."
        docker-compose --profile monitoring logs -f grafana
        ;;
    7)
        echo "📧 Logs de MailHog..."
        docker-compose -f docker-compose.dev.yml logs -f mailhog
        ;;
    8)
        echo "📋 Logs de tous les services..."
        docker-compose logs -f
        ;;
    9)
        echo "📋 Logs récents de tous les services..."
        docker-compose logs --tail=100
        ;;
    *)
        echo "❌ Choix invalide"
        exit 1
        ;;
esac
