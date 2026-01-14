# VoyageConnect - Guide de Lancement

## 🚀 Démarrage Rapide

### Prérequis
- **Java 8** (OpenJDK 1.8.0_392 recommandé)
- **Maven 3.6+**
- **Navigateur web moderne**

### Lancement de l'application

#### Option 1 - Script Automatique (Recommandé)
```bash
# Exécuter le script de lancement
run-working.bat
```

#### Option 2 - Manuel
```bash
# Configurer Java 8
set JAVA_HOME=C:\Java\java-1.8.0-openjdk-1.8.0.392-1.b08.redhat.windows.x86_64
set PATH=%PATH%;%JAVA_HOME%\bin

# Compiler et lancer
mvn clean compile spring-boot:run -f pom-simple.xml
```

### Accès à l'application
- **Application**: http://localhost:8080
- **Console H2**: http://localhost:8080/h2-console (si activé)

## 📋 Fonctionnalités Disponibles

### ✅ Ce qui fonctionne
- **Page d'accueil** avec interface moderne Bootstrap 5
- **Navigation responsive** avec menu principal
- **Design professionnel** avec Font Awesome
- **Spring Boot** fonctionnel avec Java 8
- **JSP** correctement configuré
- **CSS/JS** statiques accessibles

### 🎯 Interface Utilisateur
- **Header** avec branding VoyageConnect
- **Hero section** avec message de bienvenue
- **Boutons d'action** interactifs
- **Design responsive** mobile-friendly
- **Icônes professionnelles** Font Awesome 6.4

## 🔧 Structure du Projet

```
VoyageConnect/
├── src/
│   ├── main/
│   │   ├── java/com/voyageconnect/
│   │   │   ├── VoyageConnectApplication.java
│   │   │   └── controller/
│   │   │       └── HomeController.java
│   │   └── resources/
│   │       ├── WEB-INF/
│   │       │   └── jsp/
│   │       │       └── index.jsp
│   │       └── application.properties
├── pom-simple.xml
├── run-working.bat
└── README-LANCEMENT.md
```

## 🛠️ Scripts Disponibles

### run-working.bat
- **Nettoie** le projet
- **Crée** l'application de base
- **Compile** avec Java 8
- **Démarre** le serveur sur port 8080

### Commandes incluses
- `clean` - Nettoyage des fichiers compilés
- `compile` - Compilation avec Java 8
- `spring-boot:run` - Démarrage de l'application

## 📝 Configuration

### application.properties
```properties
server.port=8080
spring.mvc.view.prefix=/WEB-INF/jsp/
spring.mvc.view.suffix=.jsp
logging.level.org.springframework=WARN
logging.level.com.voyageconnect=INFO
```

### pom-simple.xml
- **Spring Boot 2.7.18** (compatible Java 8)
- **JSP Support** avec Jasper
- **Bootstrap 5** via CDN
- **Font Awesome** via CDN

## 🎨 Technologies Utilisées

- **Java 8** - Runtime principal
- **Spring Boot 2.7.18** - Framework backend
- **JSP** - Moteur de templates
- **Bootstrap 5.3.0** - Framework CSS
- **Font Awesome 6.4.0** - Icônes
- **Maven** - Gestion de dépendances

## 🚀 Personnalisation

### Modifier la page d'accueil
Éditer `src/main/resources/WEB-INF/jsp/index.jsp`

### Ajouter un contrôleur
Créer dans `src/main/java/com/voyageconnect/controller/`

### Changer le port
Modifier `server.port` dans `application.properties`

## 🔍 Débogage

### Problèmes courants
1. **Java non trouvé**: Vérifier JAVA_HOME
2. **Port occupé**: Changer le port dans application.properties
3. **Compilation échoue**: Utiliser `mvn clean` avant de recompiler

### Logs
Les logs s'affichent directement dans la console lors du démarrage.

## 📞 Support

### Commandes utiles
```bash
# Vérifier Java
java -version

# Vérifier Maven
mvn -version

# Nettoyer et recompiler
mvn clean compile

# Lancer en mode debug
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug"
```

## 🎯 Prochaines Étapes

Pour étendre l'application:
1. **Ajouter la base de données** PostgreSQL/H2
2. **Implémenter l'authentification** Spring Security
3. **Créer les entités** JPA
4. **Développer les services** métier
5. **Ajouter les formulaires** de réservation

---

**VoyageConnect est prêt à être utilisé!** 🎉

Lancez simplement `run-working.bat` et accédez à http://localhost:8080
