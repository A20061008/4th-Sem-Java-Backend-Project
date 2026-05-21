@echo off
rem Disables command echoing in the terminal to keep build logs clean and readable
title ParvaM Console Compiler and Deployment Engine
rem Configures the active command prompt window title bar
color 0B
rem Sets terminal color to a professional developer neon-blue-on-black interface

echo ==========================================================
rem Outputs a line division header for compilation logs
echo PARVAM JAVA WEB APPLICATION DEPLOYMENT
rem Outputs the name of the deploying system
echo ==========================================================
rem Outputs closing line division for the deployment header
echo.
rem Outputs an empty newline for console spacing

:: Set Directory variables
rem [SET VARIABLE]: Configures the local directory path containing the active project source files dynamically
set SOURCE_DIR=%~dp0
if "%SOURCE_DIR:~-1%"=="\" set SOURCE_DIR=%SOURCE_DIR:~0,-1%

rem [SET VARIABLE]: Configures the target folder containing local XAMPP Tomcat server installation files
rem Dynamically checks standard install routes (C:\xampp\tomcat or D:\xampp\tomcat) automatically
if exist "C:\xampp\tomcat" (
    set TOMCAT_DIR=C:\xampp\tomcat
) else if exist "D:\xampp\tomcat" (
    set TOMCAT_DIR=D:\xampp\tomcat
) else (
    set TOMCAT_DIR=C:\xampp\tomcat
)

rem [SET VARIABLE]: Configures the final hosting directory inside Tomcat webapps where servlet builds run
set DEPLOY_DIR=%TOMCAT_DIR%\webapps\student_app

rem [SET VARIABLE]: Configures local filesystem location of the required MySQL Connector J database jar inside project lib/
set MYSQL_JAR=%SOURCE_DIR%\lib\mysql-connector-j-9.7.0.jar

echo [1/5] Creating strict Tomcat WEB-INF directory trees...
rem Outputs step 1 heading: starting deployment path builds
if not exist "%DEPLOY_DIR%" mkdir "%DEPLOY_DIR%"
rem Verifies and creates student_app root context folder if not present
if not exist "%DEPLOY_DIR%\web" mkdir "%DEPLOY_DIR%\web"
rem Creates web assets directory if missing
if not exist "%DEPLOY_DIR%\web\html" mkdir "%DEPLOY_DIR%\web\html"
rem Creates html views folder under deploy directory if missing
if not exist "%DEPLOY_DIR%\web\css" mkdir "%DEPLOY_DIR%\web\css"
rem Creates style stylesheets folder under deploy directory if missing
if not exist "%DEPLOY_DIR%\web\js" mkdir "%DEPLOY_DIR%\web\js"
rem Creates javascript scripts folder under deploy directory if missing
if not exist "%DEPLOY_DIR%\web\images" mkdir "%DEPLOY_DIR%\web\images"
rem Creates static images asset folder under Tomcat deploy directory if missing
if not exist "%DEPLOY_DIR%\WEB-INF" mkdir "%DEPLOY_DIR%\WEB-INF"
rem Creates standard Java Web Application configuration folder if missing
if not exist "%DEPLOY_DIR%\WEB-INF\classes" mkdir "%DEPLOY_DIR%\WEB-INF\classes"
rem Creates compiled servlet class mapping destination directory if missing
if not exist "%DEPLOY_DIR%\WEB-INF\lib" mkdir "%DEPLOY_DIR%\WEB-INF\lib"
rem Creates Java dependencies library mapping folder if missing
echo [OK] Directory structures verified.
rem Logs successful verification of all target deployment structures
echo.
rem Logs an empty newline for terminal spacing

echo [2/5] Migrating static front-end assets...
rem Outputs step 2 heading: starting migration of static templates
copy /Y "%SOURCE_DIR%\web\html\*.html" "%DEPLOY_DIR%\web\html\" >nul
rem Copies all HTML views and templates to Tomcat web folder, hiding copy logs
copy /Y "%SOURCE_DIR%\web\css\*.css" "%DEPLOY_DIR%\web\css\" >nul
rem Copies the main stylesheet to Tomcat css folder, hiding logs
copy /Y "%SOURCE_DIR%\web\js\*.js" "%DEPLOY_DIR%\web\js\" >nul
rem Copies javascript main script to Tomcat js folder, hiding logs
copy /Y "%SOURCE_DIR%\web\images\*.*" "%DEPLOY_DIR%\web\images\" >nul
rem Copies the ParvaM logo AVIF image file to Tomcat images folder, hiding logs
copy /Y "%SOURCE_DIR%\WEB-INF\web.xml" "%DEPLOY_DIR%\WEB-INF\" >nul
rem Copies Tomcat server mapping web.xml configurations file, hiding logs
echo [OK] Front-end assets migrated successfully.
rem Logs success confirmation for static assets deployment
echo.
rem Logs an empty newline for spacing

echo [3/5] Binding MySQL Connector J Jar file...
rem Outputs step 3 heading: copying JDBC drivers
copy /Y "%MYSQL_JAR%" "%DEPLOY_DIR%\WEB-INF\lib\" >nul
rem Locks JDBC database driver JAR specifically under WEB-INF/lib to let Tomcat resolve connections
echo [OK] Database driver locked into WEB-INF/lib.
rem Logs successful binding of MySQL driver file
echo.
rem Logs spacing empty newline

echo [4/5] Compiling backend Servlets, Models, and DAOs...
rem Outputs step 4 heading: launching Java compilation
javac -encoding UTF-8 -cp "%TOMCAT_DIR%\lib\servlet-api.jar;%MYSQL_JAR%" -d "%DEPLOY_DIR%\WEB-INF\classes" "%SOURCE_DIR%\src\config\*.java" "%SOURCE_DIR%\src\models\*.java" "%SOURCE_DIR%\src\dao\*.java" "%SOURCE_DIR%\src\controllers\*.java"
rem Compiles all java files under config, models, dao, and controllers in UTF-8 encoding, placing class mappings directly in WEB-INF/classes

if %errorlevel% neq 0 (
    rem Evaluates compiler exit code: checks if javac returned compilation error levels
    echo.
    rem Logs empty spacing newline
    echo [ERROR]: Backend compilation crashed!
    rem Logs warning indicator highlighting compile crash
    echo Ensure Tomcat is fully closed or XAMPP ports are verified.
    rem Logs common remedies for compilation failures
    echo.
    rem Logs spacing newline
    pause
    rem Halts terminal window to let developer inspect compile errors
    exit /b %errorlevel%
    rem Aborts script execution, forwarding the javac error level
)
rem Ends compilation verification conditional block
echo [OK] Java source compilation succeeded. Class files mapped to WEB-INF/classes.
rem Logs successful completion of Java compilation
echo.
rem Logs spacing empty newline

echo [5/5] DEPLOYMENT COMPLETED SUCCESSFULLY!
rem Outputs step 5 heading: deployment completion confirmation
echo ==========================================================
rem Logs divider line
echo Catalog AI E-Commerce Product Catalog is now hosted on XAMPP Tomcat!
rem Logs final host statement
echo.
rem Logs spacing newline
echo TO START THE WEB APPLICATION:
rem Logs instructions title
echo 1. Open your XAMPP Control Panel.
rem Logs step 1 of hosting instructions
echo 2. Click the [Start] button next to "Tomcat" and "MySQL".
rem Logs step 2 of hosting instructions
echo 3. Open your browser and navigate to:
rem Logs step 3 of hosting instructions
echo    URL: http://localhost:8080/student_app/
rem Logs hosting URL address
echo ==========================================================
rem Logs division boundary line
echo.
rem Logs spacing newline
pause
rem Pauses process to let developer verify successful completion
