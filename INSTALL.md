# Installation Guide for VoyageConnect

## Prerequisites

### Required Software

1. **Java 21+**
   - Download from: https://adoptium.net/
   - Recommended: Eclipse Temurin JDK 21
   - Set JAVA_HOME environment variable
   - Add %JAVA_HOME%\bin to PATH

2. **Maven 3.8+** (Optional - wrapper included)
   - Download from: https://maven.apache.org/download.cgi
   - Or use the included Maven wrapper

3. **Git** (Optional)
   - Download from: https://git-scm.com/download-win

## Installation Steps

### 1. Java Installation

```bash
# Download and install Java 21
# Example for Windows:
# 1. Download JDK from https://adoptium.net/
# 2. Install to C:\Program Files\Eclipse Adoptium\jdk-21.0.2.101-hotspot
# 3. Set environment variables:
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-21.0.2.101-hotspot"
setx PATH "%PATH%;%JAVA_HOME%\bin"
```

### 2. Project Setup

```bash
# Clone the repository
git clone https://github.com/voyageconnect/voyageconnect.git
cd voyageconnect

# Verify project structure
test-without-java.bat
```

### 3. Database Setup (Optional for development)

```bash
# Using Docker (recommended)
docker run -d --name postgres-voyageconnect \
  -e POSTGRES_DB=voyageconnect \
  -e POSTGRES_USER=voyageconnect \
  -e POSTGRES_PASSWORD=voyageconnect123 \
  -p 5432:5432 \
  postgres:15

# Or install PostgreSQL locally
# Download from: https://www.postgresql.org/download/windows/
```

### 4. Running the Application

```bash
# Using Maven wrapper (recommended)
.\mvnw.cmd spring-boot:run

# Or using installed Maven
mvn spring-boot:run

# Or using Docker
docker-compose up -d
```

## Verification

### 1. Test Compilation

```bash
# Run the validation script
test-without-java.bat

# Expected output:
# ✓ Project structure OK
# ✓ Key files OK
# ✓ Test files OK
# ✓ Maven wrapper OK
# ✓ Compilation successful!
```

### 2. Access the Application

Once running, access the application at:
- **Main Application**: http://localhost:8080
- **Health Check**: http://localhost:8080/actuator/health
- **API Documentation**: http://localhost:8080/swagger-ui.html (if configured)

### 3. Default Credentials

- **Admin**: username: `admin`, password: `Admin123!`
- **Test User**: username: `testuser`, password: `TestUser123!`

## Troubleshooting

### Java Issues

**Problem**: `java: command not found`
```bash
# Check Java installation
java -version

# Check JAVA_HOME
echo %JAVA_HOME%

# Check PATH
echo %PATH% | findstr java
```

**Solution**: Install Java 21+ and set environment variables properly.

### Maven Issues

**Problem**: `mvn: command not found`
```bash
# Use the included wrapper
.\mvnw.cmd --version

# Or install Maven globally
# Download from https://maven.apache.org/download.cgi
```

### Compilation Issues

**Problem**: Compilation fails
```bash
# Clean and rebuild
.\mvnw.cmd clean compile

# Check for specific errors
.\mvnw.cmd compile -X
```

### Database Issues

**Problem**: Database connection failed
```bash
# Check PostgreSQL is running
docker ps | findstr postgres

# Test connection
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=local
```

## Development Setup

### IDE Configuration

#### IntelliJ IDEA

1. **Import Project**: File → Open → Select `pom.xml`
2. **Set JDK**: File → Project Structure → Project SDK → Select Java 21
3. **Configure Maven**: File → Settings → Build Tools → Maven
4. **Code Style**: Import `checkstyle.xml` in Settings → Editor → Code Style

#### VS Code

1. **Install Extensions**:
   - Extension Pack for Java
   - Spring Boot Extension Pack
   - Maven for Java

2. **Open Project**: File → Open Folder → Select project directory

### Running Tests

```bash
# Run all tests
.\mvnw.cmd test

# Run specific test
.\mvnw.cmd test -Dtest=UserServiceTest

# Run with coverage
.\mvnw.cmd test jacoco:report
```

### Building for Production

```bash
# Build JAR
.\mvnw.cmd clean package -DskipTests

# Build Docker image
docker build -t voyageconnect:latest .

# Run with Docker
docker run -p 8080:8080 voyageconnect:latest
```

## Environment Variables

Create `.env` file for development:

```bash
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=voyageconnect
DB_USERNAME=voyageconnect
DB_PASSWORD=voyageconnect123

# Application
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
LOG_LEVEL=DEBUG

# Security
JWT_SECRET=your-secret-key-256-bits-long
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:8080
```

## Next Steps

1. **Explore the Application**: Browse to http://localhost:8080
2. **Review Documentation**: Check `docs/` folder for API documentation
3. **Run Tests**: Execute test suite to verify functionality
4. **Customize**: Modify configuration files for your environment
5. **Contribute**: See `docs/CONTRIBUTING.md` for contribution guidelines

## Support

If you encounter issues:

1. **Check logs**: Look at console output for error messages
2. **Verify prerequisites**: Ensure all required software is installed
3. **Run diagnostics**: Use `test-without-java.bat` for project validation
4. **Check documentation**: Review `docs/DEPLOYMENT.md` for deployment issues
5. **Create issue**: Report problems on GitHub Issues

## Quick Start Commands

```bash
# Complete setup and run
git clone https://github.com/voyageconnect/voyageconnect.git
cd voyageconnect
test-without-java.bat
.\mvnw.cmd spring-boot:run

# Or with Docker
docker-compose up -d
```

---

For more detailed information, see the full documentation in the `docs/` folder.
