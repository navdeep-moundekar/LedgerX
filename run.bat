@echo off
setlocal
cd /d "%~dp0"
if not exist db.properties if not defined LEDGERX_DB_USER (echo Copy db.properties.example to db.properties and edit your MySQL credentials. & exit /b 1)
if exist target\ledgerx-1.0.0.jar (
 java -jar target\ledgerx-1.0.0.jar
 goto :done
)
if not exist lib\*.jar (echo Put MySQL Connector/J JAR into lib or run mvn clean package first. & exit /b 1)
if not exist build\classes\com\ledgerx\Main.class call build.bat
if errorlevel 1 exit /b 1
java -cp "build\classes;lib\*" com.ledgerx.Main
:done
exit /b %errorlevel%
