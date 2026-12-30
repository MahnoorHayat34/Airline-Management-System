@echo off
cd /d "%~dp0"
if not exist classes mkdir classes
javac -encoding UTF-8 -cp layout.jar -d classes src\airlinemanagementsystem\*.java
if errorlevel 1 (pause & exit /b 1)
java -Dsun.java2d.uiScale=1 -cp "classes;layout.jar" airlinemanagementsystem.App
