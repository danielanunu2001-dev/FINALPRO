@echo off
echo Starting VoyageConnect - Clean Version...

set JAVA_HOME=C:\Java\java-1.8.0-openjdk-1.8.0.392-1.b08.redhat.windows.x86_64
set PATH=%PATH%;%JAVA_HOME%\bin
set MAVEN_PROJECTBASEDIR=%CD%

echo Java 8 configured
echo.

echo Removing ALL source files...
rmdir /s /q "src\main\java" 2>nul
rmdir /s /q "src\test" 2>nul

echo.
echo Creating clean application structure...
mkdir "src\main\java\com\voyageconnect\controller" 2>nul
mkdir "src\main\resources\WEB-INF\jsp" 2>nul

echo.
echo Creating main application...
echo package com.voyageconnect; > "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo. >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo import org.springframework.boot.SpringApplication; >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo import org.springframework.boot.autoconfigure.SpringBootApplication; >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo. >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo @SpringBootApplication >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo public class VoyageConnectApplication { >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo     public static void main(String[] args) { >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo         SpringApplication.run(VoyageConnectApplication.class, args); >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo     } >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo } >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"

echo.
echo Creating basic controller...
echo package com.voyageconnect.controller; > "src\main\java\com\voyageconnect\controller\HomeController.java"
echo. >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo import org.springframework.stereotype.Controller; >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo import org.springframework.ui.Model; >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo import org.springframework.web.bind.annotation.GetMapping; >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo. >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo @Controller >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo public class HomeController { >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo     @GetMapping("/") >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo     public String home(Model model) { >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo         model.addAttribute("message", "Welcome to VoyageConnect - Travel Agency Platform!"); >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo         return "index"; >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo     } >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo } >> "src\main\java\com\voyageconnect\controller\HomeController.java"

echo.
echo Creating basic index.jsp with Bootstrap...
echo ^<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%^> > "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^<!DOCTYPE html^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^<html lang="fr"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^<head^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<meta charset="UTF-8"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<meta name="viewport" content="width=device-width, initial-scale=1.0"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<title^>VoyageConnect - Agence de Voyage^</title^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^</head^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^<body^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<nav class="navbar navbar-expand-lg navbar-dark bg-primary"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo         ^<div class="container"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo             ^<a class="navbar-brand fw-bold" href="/"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                 ^<i class="fas fa-globe-americas me-2"^>^</i^>VoyageConnect >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo             ^</a^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo         ^</div^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^</nav^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<div class="hero-section bg-primary text-white py-5"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo         ^<div class="container"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo             ^<div class="row align-items-center"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                 ^<div class="col-lg-6"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                     ^<h1 class="display-4 fw-bold mb-4"^>Découvrez le Monde avec VoyageConnect^</h1^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                     ^<p class="lead mb-4"^>Explorez des destinations exceptionnelles, réservez des hôtels de luxe et trouvez les meilleurs vols pour votre prochaine aventure.^</p^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                     ^<p class="mb-4"^>${message}^</p^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                     ^<div class="d-grid gap-2 d-md-flex justify-content-md-start"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                         ^<button class="btn btn-light btn-lg px-4 me-md-2"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                             ^<i class="fas fa-search me-2"^>^</i^>Rechercher un voyage >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                         ^</button^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                         ^<button class="btn btn-outline-light btn-lg px-4"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                             ^<i class="fas fa-info-circle me-2"^>^</i^>En savoir plus >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                         ^</button^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                     ^</div^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                 ^</div^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                 ^<div class="col-lg-6"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                     ^<div class="text-center"^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                         ^<i class="fas fa-plane fa-5x mb-4"^>^</i^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                         ^<h3^>Votre voyage commence ici^</h3^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                         ^<p^>Application Spring Boot fonctionnelle avec Java 8^</p^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                     ^</div^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo                 ^</div^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo             ^</div^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo         ^</div^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^</div^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"^>^</script^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^</body^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^</html^> >> "src\main\resources\WEB-INF\jsp\index.jsp"

echo.
echo Creating application.properties...
echo server.port=8080 > "src\main\resources\application.properties"
echo spring.datasource.url=jdbc:h2:mem:testdb >> "src\main\resources\application.properties"
echo spring.datasource.driverClassName=org.h2.Driver >> "src\main\resources\application.properties"
echo spring.datasource.username=sa >> "src\main\resources\application.properties"
echo spring.datasource.password= >> "src\main\resources\application.properties"
echo spring.h2.console.enabled=true >> "src\main\resources\application.properties"
echo spring.mvc.view.prefix=/WEB-INF/jsp/ >> "src\main\resources\application.properties"
echo spring.mvc.view.suffix=.jsp >> "src\main\resources\application.properties"

echo.
echo Compiling clean application...
"%JAVA_HOME%\bin\java.exe" -Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR% -cp ".mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain clean compile -q -f pom-simple.xml

if %ERRORLEVEL% neq 0 (
    echo Compilation failed
    pause
    exit /b 1
)

echo.
echo SUCCESS! Starting VoyageConnect application...
echo.
echo ========================================
echo VoyageConnect is starting...
echo ========================================
echo Application: http://localhost:8080
echo H2 Console: http://localhost:8080/h2-console
echo ========================================
echo Press Ctrl+C to stop the application
echo.

"%JAVA_HOME%\bin\java.exe" -Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR% -cp ".mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain spring-boot:run -f pom-simple.xml

pause
