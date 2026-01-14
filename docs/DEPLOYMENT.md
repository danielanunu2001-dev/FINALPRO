# Deployment Guide

This guide covers deploying VoyageConnect to various environments including development, staging, and production.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Environment Configuration](#environment-configuration)
3. [Local Development](#local-development)
4. [Docker Deployment](#docker-deployment)
5. [Kubernetes Deployment](#kubernetes-deployment)
6. [Cloud Deployment](#cloud-deployment)
7. [Monitoring and Logging](#monitoring-and-logging)
8. [Security Considerations](#security-considerations)
9. [Troubleshooting](#troubleshooting)

## Prerequisites

### Required Software

- **Java 21+** (OpenJDK recommended)
- **Maven 3.8+**
- **PostgreSQL 15+**
- **Redis 7+**
- **Docker 20.10+** and **Docker Compose 2.0+**
- **Git 2.30+**

### System Requirements

- **Minimum**: 2 CPU cores, 4GB RAM, 20GB storage
- **Recommended**: 4 CPU cores, 8GB RAM, 50GB storage
- **Production**: 8+ CPU cores, 16GB+ RAM, 100GB+ SSD storage

## Environment Configuration

### Environment Variables

Create a `.env` file with the following variables:

```bash
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=voyageconnect
DB_USERNAME=voyageconnect
DB_PASSWORD=your_secure_password

# Application Configuration
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=prod
LOG_LEVEL=INFO

# Security Configuration
JWT_SECRET=your_jwt_secret_key_256_bits_long
CORS_ALLOWED_ORIGINS=https://yourdomain.com,https://www.yourdomain.com

# Payment Configuration
STRIPE_SECRET_KEY=sk_live_your_stripe_secret_key
STRIPE_WEBHOOK_SECRET=whsec_your_webhook_secret
PAYPAL_CLIENT_ID=your_paypal_client_id
PAYPAL_CLIENT_SECRET=your_paypal_client_secret

# Email Configuration
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_email_password

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password

# Monitoring
PROMETHEUS_ENABLED=true
GRAFANA_ADMIN_PASSWORD=your_grafana_password
```

### Database Setup

```sql
-- Create database
CREATE DATABASE voyageconnect;

-- Create user
CREATE USER voyageconnect WITH ENCRYPTED PASSWORD 'your_secure_password';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE voyageconnect TO voyageconnect;

-- Connect to database
\c voyageconnect;

-- Grant schema privileges
GRANT ALL ON SCHEMA public TO voyageconnect;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO voyageconnect;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO voyageconnect;
```

## Local Development

### Quick Start

```bash
# Clone the repository
git clone https://github.com/voyageconnect/voyageconnect.git
cd voyageconnect

# Copy environment template
cp .env.example .env

# Edit environment variables
nano .env

# Start with Docker (recommended)
./scripts/docker-start.sh

# Or run locally
mvn clean spring-boot:run -Dspring-boot.run.profiles=local
```

### Database Migration

```bash
# Run database migrations
mvn flyway:migrate -Dflyway.url=jdbc:postgresql://localhost:5432/voyageconnect \
  -Dflyway.user=voyageconnect -Dflyway.password=your_password

# Check migration status
mvn flyway:info
```

### Development Tools

```bash
# Run tests with coverage
mvn clean test jacoco:report

# Run code quality checks
mvn checkstyle:check spotbugs:check pmd:check

# Run security scan
mvn dependency-check:check

# Generate documentation
mvn javadoc:javadoc
```

## Docker Deployment

### Production Docker Compose

```bash
# Create production environment file
cp .env.example .env.prod

# Edit production variables
nano .env.prod

# Deploy with Docker Compose
docker-compose --env-file .env.prod -f docker-compose.yml up -d

# Check deployment status
docker-compose ps

# View logs
docker-compose logs -f app
```

### Docker Build and Push

```bash
# Build Docker image
docker build -t voyageconnect/voyageconnect:latest .

# Tag for registry
docker tag voyageconnect/voyageconnect:latest \
  your-registry.com/voyageconnect:latest

# Push to registry
docker push your-registry.com/voyageconnect:latest
```

### Docker Health Checks

```bash
# Check application health
curl -f http://localhost:8080/actuator/health

# Check database health
curl -f http://localhost:8080/actuator/health/db

# Check Redis health
curl -f http://localhost:8080/actuator/health/redis
```

## Kubernetes Deployment

### Prerequisites

- **Kubernetes cluster** (v1.24+)
- **kubectl** configured
- **Helm 3** (optional)

### Namespace Setup

```bash
# Create namespace
kubectl create namespace voyageconnect

# Set default namespace
kubectl config set-context --current --namespace=voyageconnect
```

### Secrets

```bash
# Create secrets from environment file
kubectl create secret generic voyageconnect-secrets \
  --from-env-file=.env.prod

# Create database secret
kubectl create secret generic postgres-secret \
  --from-literal=username=voyageconnect \
  --from-literal=password=your_secure_password

# Create Redis secret
kubectl create secret generic redis-secret \
  --from-literal=password=your_redis_password
```

### ConfigMaps

```bash
# Create application config
kubectl create configmap voyageconnect-config \
  --from-file=src/main/resources/application-prod.properties
```

### Database Deployment

```yaml
# postgres-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: postgres
spec:
  replicas: 1
  selector:
    matchLabels:
      app: postgres
  template:
    metadata:
      labels:
        app: postgres
    spec:
      containers:
      - name: postgres
        image: postgres:15
        env:
        - name: POSTGRES_DB
          value: voyageconnect
        - name: POSTGRES_USER
          valueFrom:
            secretKeyRef:
              name: postgres-secret
              key: username
        - name: POSTGRES_PASSWORD
          valueFrom:
            secretKeyRef:
              name: postgres-secret
              key: password
        ports:
        - containerPort: 5432
        volumeMounts:
        - name: postgres-storage
          mountPath: /var/lib/postgresql/data
      volumes:
      - name: postgres-storage
        persistentVolumeClaim:
          claimName: postgres-pvc
---
apiVersion: v1
kind: Service
metadata:
  name: postgres-service
spec:
  selector:
    app: postgres
  ports:
  - port: 5432
    targetPort: 5432
```

### Application Deployment

```yaml
# app-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: voyageconnect-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: voyageconnect-app
  template:
    metadata:
      labels:
        app: voyageconnect-app
    spec:
      containers:
      - name: voyageconnect
        image: voyageconnect/voyageconnect:latest
        ports:
        - containerPort: 8080
        envFrom:
        - secretRef:
            name: voyageconnect-secrets
        - configMapRef:
            name: voyageconnect-config
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 60
          periodSeconds: 30
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
---
apiVersion: v1
kind: Service
metadata:
  name: voyageconnect-service
spec:
  selector:
    app: voyageconnect-app
  ports:
  - port: 80
    targetPort: 8080
  type: LoadBalancer
```

### Ingress Configuration

```yaml
# ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: voyageconnect-ingress
  annotations:
    kubernetes.io/ingress.class: nginx
    cert-manager.io/cluster-issuer: letsencrypt-prod
    nginx.ingress.kubernetes.io/rate-limit: "100"
    nginx.ingress.kubernetes.io/rate-limit-window: "1m"
spec:
  tls:
  - hosts:
    - api.voyageconnect.com
    secretName: voyageconnect-tls
  rules:
  - host: api.voyageconnect.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: voyageconnect-service
            port:
              number: 80
```

### Deploy to Kubernetes

```bash
# Apply all configurations
kubectl apply -f k8s/

# Check deployment status
kubectl get pods -w

# Check services
kubectl get services

# Check ingress
kubectl get ingress
```

## Cloud Deployment

### AWS ECS

```bash
# Create ECS cluster
aws ecs create-cluster --cluster-name voyageconnect

# Create task definition
aws ecs register-task-definition --cli-input-json file://task-definition.json

# Create service
aws ecs create-service \
  --cluster voyageconnect \
  --service-name voyageconnect-service \
  --task-definition voyageconnect:1 \
  --desired-count 2
```

### Google Cloud Run

```bash
# Build and push to GCR
gcloud builds submit --tag gcr.io/PROJECT-ID/voyageconnect

# Deploy to Cloud Run
gcloud run deploy voyageconnect \
  --image gcr.io/PROJECT-ID/voyageconnect \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated
```

### Azure Container Instances

```bash
# Create resource group
az group create --name voyageconnect-rg --location eastus

# Deploy container
az container create \
  --resource-group voyageconnect-rg \
  --name voyageconnect-app \
  --image voyageconnect/voyageconnect:latest \
  --cpu 2 \
  --memory 4 \
  --ports 8080
```

## Monitoring and Logging

### Prometheus Metrics

Access metrics at: `http://localhost:8080/actuator/prometheus`

Key metrics to monitor:
- `http_server_requests_seconds_count`
- `jvm_memory_used_bytes`
- `database_connections_active`
- `cache_gets_total`

### Grafana Dashboards

Pre-configured dashboards:
- Application Performance
- Database Performance
- Infrastructure Metrics
- Business Metrics

### Log Aggregation

```bash
# View application logs
docker-compose logs -f app

# View structured logs
curl -s http://localhost:8080/actuator/loggers | jq

# Change log level
curl -X POST http://localhost:8080/actuator/loggers/com.voyageconnect \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": "DEBUG"}'
```

### Alerting

Configure alerts for:
- High error rates (>5%)
- High response times (>2s)
- Database connection issues
- Memory usage >80%
- Disk space >90%

## Security Considerations

### SSL/TLS Configuration

```nginx
# Nginx SSL configuration
server {
    listen 443 ssl http2;
    server_name api.voyageconnect.com;
    
    ssl_certificate /etc/ssl/certs/voyageconnect.crt;
    ssl_certificate_key /etc/ssl/private/voyageconnect.key;
    
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES256-GCM-SHA512:DHE-RSA-AES256-GCM-SHA512;
    ssl_prefer_server_ciphers off;
}
```

### Security Headers

```bash
# Add security headers
curl -H "X-Content-Type-Options: nosniff" \
     -H "X-Frame-Options: DENY" \
     -H "X-XSS-Protection: 1; mode=block" \
     -H "Strict-Transport-Security: max-age=31536000" \
     https://api.voyageconnect.com
```

### Firewall Rules

```bash
# Allow only necessary ports
ufw allow 22/tcp    # SSH
ufw allow 80/tcp    # HTTP
ufw allow 443/tcp   # HTTPS
ufw deny 5432/tcp  # PostgreSQL (internal only)
ufw deny 6379/tcp  # Redis (internal only)
```

## Troubleshooting

### Common Issues

#### Application Won't Start

```bash
# Check logs
docker-compose logs app

# Check database connection
docker-compose exec app nc -z postgres 5432

# Check environment variables
docker-compose exec app env | grep SPRING
```

#### Database Connection Issues

```bash
# Test database connectivity
docker-compose exec postgres psql -U voyageconnect -d voyageconnect

# Check connection pool
curl -s http://localhost:8080/actuator/health/db | jq
```

#### High Memory Usage

```bash
# Check JVM memory
curl -s http://localhost:8080/actuator/metrics/jvm.memory.used

# Analyze heap dump
jmap -dump:format=b,file=heap.hprof <pid>
```

#### Performance Issues

```bash
# Check response times
curl -w "@curl-format.txt" -o /dev/null -s http://localhost:8080/api/v1/voyages

# Analyze thread dumps
curl -s http://localhost:8080/actuator/threaddump
```

### Health Check Script

```bash
#!/bin/bash
# health-check.sh

APP_URL="http://localhost:8080"
MAX_RETRIES=30
RETRY_INTERVAL=5

for i in $(seq 1 $MAX_RETRIES); do
    if curl -f "$APP_URL/actuator/health" > /dev/null 2>&1; then
        echo "✅ Application is healthy"
        exit 0
    fi
    
    echo "⏳ Waiting for application to be healthy... ($i/$MAX_RETRIES)"
    sleep $RETRY_INTERVAL
done

echo "❌ Application failed to become healthy"
exit 1
```

### Log Analysis

```bash
# Filter error logs
docker-compose logs app | grep ERROR

# Analyze response times
docker-compose logs app | grep "completed in" | awk '{print $NF}' | sort -n

# Monitor database queries
docker-compose logs app | grep "Hibernate:" | tail -f
```

## Backup and Recovery

### Database Backup

```bash
# Create backup
docker-compose exec postgres pg_dump -U voyageconnect voyageconnect > backup.sql

# Restore backup
docker-compose exec -T postgres psql -U voyageconnect voyageconnect < backup.sql

# Automated backup
0 2 * * * /path/to/backup-script.sh
```

### Application Backup

```bash
# Backup application data
docker run --rm -v voyageconnect_app-data:/data -v $(pwd):/backup \
  alpine tar czf /backup/app-data-backup.tar.gz -C /data .

# Restore application data
docker run --rm -v voyageconnect_app-data:/data -v $(pwd):/backup \
  alpine tar xzf /backup/app-data-backup.tar.gz -C /data
```

---

For additional support, refer to the [GitHub Issues](https://github.com/voyageconnect/voyageconnect/issues) or contact the development team.
