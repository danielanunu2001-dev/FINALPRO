# Étape 1: Build avec Maven
FROM maven:3.9.4-openjdk-21-slim AS build

# Définir le répertoire de travail
WORKDIR /app

# Copier les fichiers de configuration Maven
COPY pom.xml .
COPY src ./src

# Télécharger les dépendances Maven (en cache pour optimiser)
RUN mvn dependency:go-offline -B

# Compiler l'application
RUN mvn clean package -DskipTests -B

# Étape 2: Runtime avec OpenJDK 21
FROM openjdk:21-jre-slim

# Installer les paquets nécessaires pour le runtime
RUN apt-get update && apt-get install -y \
    curl \
    wget \
    && rm -rf /var/lib/apt/lists/*

# Créer un utilisateur non-root pour la sécurité
RUN groupadd -r voyageconnect && useradd -r -g voyageconnect voyageconnect

# Définir le répertoire de travail
WORKDIR /app

# Copier le JAR depuis l'étape de build
COPY --from=build /app/target/*.jar app.jar

# Créer les répertoires nécessaires
RUN mkdir -p /app/logs /app/temp && \
    chown -R voyageconnect:voyageconnect /app

# Changer vers l'utilisateur non-root
USER voyageconnect

# Exposer le port 8080
EXPOSE 8080

# Variables d'environnement
ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseG1GC -XX:+UseContainerSupport"
ENV SPRING_PROFILES_ACTIVE=prod
ENV SERVER_PORT=8080

# Commande de démarrage avec health check
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar app.jar"]

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Labels pour la métadonnée
LABEL maintainer="VoyageConnect Team" \
      version="1.0.0" \
      description="VoyageConnect - Plateforme de réservation de voyages" \
      org.opencontainers.image.source="https://github.com/voyageconnect/voyageconnect" \
      org.opencontainers.image.licenses="MIT"
