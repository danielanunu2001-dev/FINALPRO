# VoyageConnect - Agence de Voyage Complète

![VoyageConnect](https://img.shields.io/badge/VoyageConnect-Travel%20Agency-blue?style=for-the-badge&logo=java)
![Java](https://img.shields.io/badge/Java-8-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green?style=for-the-badge&logo=spring-boot)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3.0-purple?style=for-the-badge&logo=bootstrap)

## 🌍 Description

VoyageConnect est une plateforme complète de réservation de voyages développée avec Spring Boot et Java 8. L'application offre une interface moderne et responsive pour la recherche, la réservation et la gestion de voyages, hôtels et vols.

### ✨ Fonctionnalités Principales

- **🏠 Page d'accueil** moderne avec recherche rapide
- **🔍 Recherche avancée** de voyages avec filtres multiples
- **📱 Interface responsive** compatible mobile/desktop
- **🎨 Design professionnel** avec Bootstrap 5 et Font Awesome
- **🔐 Sécurité** avec Spring Security
- **🗄️ Base de données** PostgreSQL/H2
- **📊 Dashboard** administrateur
- **💳 Système de réservation** complet
- **🌍 Gestion des destinations** et hôtels

## 🚀 Lancement Rapide

### Prérequis
- **Java 8** (OpenJDK 1.8.0_392 recommandé)
- **Maven 3.6+**
- **Navigateur web moderne** (Chrome, Firefox, Edge, Safari)

### 🎯 Lancement Automatique (Recommandé)

```bash
# Lancer l'application avec le script automatisé
run-working.bat
```

Le script va automatiquement:
- ✅ Configurer Java 8
- ✅ Nettoyer le projet
- ✅ Créer l'application de base
- ✅ Compiler avec Maven
- ✅ Démarrer le serveur

### 🌐 Accès à l'Application

Une fois lancée, l'application est disponible à:
- **URL Principale**: http://localhost:8085
- **Console H2**: http://localhost:8085/h2-console (si activé)

### 📋 Utilisation de l'Application

#### 1. Page d'accueil
- Accédez à http://localhost:8085
- Découvrez les voyages en vedette
- Utilisez la recherche rapide

#### 2. Navigation
- **Menu principal**: Accueil, Voyages, Hôtels, Vols
- **Recherche**: Filtres par destination, prix, durée
- **Détails**: Informations complètes sur chaque voyage

#### 3. Actions Utilisateur
- **Consultation**: Parcourir les voyages disponibles
- **Recherche**: Trouver des destinations spécifiques
- **Navigation**: Interface intuitive et responsive

## 🏗️ Architecture Technique

### Structure du Projet
```
VoyageConnect/
├── 📁 src/main/java/com/voyageconnect/
│   ├── 🎯 VoyageConnectApplication.java      # Point d'entrée principal
│   ├── 🎮 controller/
│   │   ├── HomeController.java              # Page d'accueil
│   │   ├── SearchController.java            # Recherche de voyages
│   │   ├── AuthController.java             # Authentification
│   │   └── rest/                        # API REST
│   ├── 🏢 service/                       # Logique métier
│   ├── 🗄️ entity/                        # Entités JPA
│   ├── 📋 repository/                    # Accès données
│   ├── 🔧 config/                        # Configuration Spring
│   └── 🎨 dto/                          # Data Transfer Objects
├── 📁 src/main/resources/
│   ├── 🌐 WEB-INF/jsp/                   # Pages JSP
│   ├── 🎨 static/                        # CSS, JS, images
│   └── ⚙️ application.properties           # Configuration
├── 📦 pom-simple.xml                     # Dépendances Maven
├── 🚀 run-working.bat                    # Script de lancement
└── 📖 README-PROJET.md                  # Documentation
```

### Technologies Utilisées
| Composant | Technologie | Version |
|-----------|-------------|---------|
| **Runtime** | Java | 1.8 |
| **Framework** | Spring Boot | 2.7.18 |
| **Web** | Spring MVC | 5.3 |
| **Sécurité** | Spring Security | 5.7 |
| **Base de données** | PostgreSQL / H2 | - |
| **ORM** | Hibernate | 5.6 |
| **Templates** | JSP | 2.3 |
| **CSS** | Bootstrap | 5.3.0 |
| **Icônes** | Font Awesome | 6.4.0 |
| **Build** | Maven | 3.9+ |

## 🛠️ Configuration

### application.properties
```properties
# Configuration serveur
server.port=8085

# Configuration JSP
spring.mvc.view.prefix=/WEB-INF/jsp/
spring.mvc.view.suffix=.jsp

# Logging
logging.level.org.springframework=WARN
logging.level.com.voyageconnect=INFO

# Base de données (optionnel)
# spring.datasource.url=jdbc:postgresql://localhost:5432/voyageconnect
# spring.datasource.username=voyageconnect
# spring.datasource.password=password
```

### Variables d'Environnement
```bash
# Java 8
JAVA_HOME=C:\Java\java-1.8.0-openjdk-1.8.0.392-1.b08.redhat.windows.x86_64
PATH=%PATH%;%JAVA_HOME%\bin
```

## 🎨 Personnalisation

### Modifier l'interface
- **Page d'accueil**: `src/main/resources/WEB-INF/jsp/index.jsp`
- **CSS personnalisé**: `src/main/resources/static/css/main.css`
- **JavaScript**: `src/main/resources/static/js/main.js`

### Ajouter des fonctionnalités
1. **Nouveau contrôleur** dans `src/main/java/com/voyageconnect/controller/`
2. **Nouvelle entité** dans `src/main/java/com/voyageconnect/entity/`
3. **Nouveau service** dans `src/main/java/com/voyageconnect/service/`

### Changer le port
Modifier `server.port` dans `src/main/resources/application.properties`

## 🔍 Débogage et Dépannage

### Problèmes Courants

#### ❌ Port déjà utilisé
**Solution**: Changer le port dans `application.properties`
```properties
server.port=8083
```

#### ❌ Java non trouvé
**Solution**: Vérifier JAVA_HOME
```bash
echo %JAVA_HOME%
java -version
```

#### ❌ Compilation échoue
**Solution**: Nettoyer et recompiler
```bash
mvn clean compile
```

### Logs et Monitoring
- **Logs console**: S'affichent lors du démarrage
- **Logs application**: Configurés dans `application.properties`
- **Debug mode**: Ajouter `-Xdebug` aux JVM options

## 📚 Commandes Utiles

### Maven
```bash
# Nettoyer le projet
mvn clean

# Compiler uniquement
mvn compile

# Lancer les tests
mvn test

# Package JAR
mvn package

# Lancer l'application
mvn spring-boot:run

# Lancer avec profil spécifique
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Java
```bash
# Vérifier version Java
java -version

# Lancer avec options spécifiques
java -Xmx1024m -jar target/voyage-connect.jar

# Debug mode
java -Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005
```

## 🚀 Déploiement

### Développement Local
```bash
# Utiliser le script automatisé
run-working.bat
```

### Production
```bash
# Compiler pour production
mvn clean package -Pprod

# Lancer le JAR
java -jar target/voyage-connect.jar
```

### Docker (Optionnel)
```dockerfile
FROM openjdk:8-jdk-alpine
COPY target/voyage-connect.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 🌟 Fonctionnalités Avancées

### 🎯 Interface Utilisateur
- **Design responsive** adaptatif mobile/tablette/desktop
- **Navigation intuitive** avec menu principal
- **Recherche en temps réel** avec suggestions
- **Filtres multiples** (prix, durée, destination)
- **Affichage détaillé** avec galeries d'images

### 🔐 Sécurité
- **Authentification** sécurisée
- **Protection CSRF** sur tous les formulaires
- **Gestion des rôles** (Admin, Client, Agent)
- **Sessions sécurisées** avec timeout

### 📊 Administration
- **Dashboard** avec statistiques
- **Gestion des voyages** CRUD complet
- **Gestion des utilisateurs** avec rôles
- **Réservations** en temps réel

## 🎉 Conclusion

VoyageConnect est une **application complète et professionnelle** prête à être utilisée en développement comme en production. Elle combine les meilleures pratiques de développement avec une interface moderne et intuitive.

### 🚀 Pour Commencer
1. Clonez le projet
2. Exécutez `run-working.bat`
3. Accédez à http://localhost:8085
4. Profitez de l'application !

---

**Développé avec ❤️ par l'équipe VoyageConnect**

*Pour toute question ou contribution, n'hésitez pas à contacter l'équipe de développement.*
