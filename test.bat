@echo off
echo Setting JAVA_HOME...
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.2.101-hotspot
echo JAVA_HOME set to: %JAVA_HOME%

echo Running Maven tests...
.\mvnw.cmd clean test

echo Test execution completed.
