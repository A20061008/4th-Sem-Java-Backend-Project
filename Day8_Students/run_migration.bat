@echo off
rem Disables command echoing in the terminal window to keep log outputs clean
title Catalog AI Database Installer
rem Configures active command prompt window title bar

echo ===================================================
rem Outputs a line division header for database installer logs
echo COMPILING CATALOG DATABASE MIGRATION ENGINE...
rem Outputs seeder compiler initiation details
echo ===================================================
rem Outputs divider line

set SOURCE_DIR=%~dp0
if "%SOURCE_DIR:~-1%"=="\" set SOURCE_DIR=%SOURCE_DIR:~0,-1%
set MYSQL_JAR=%SOURCE_DIR%\lib\mysql-connector-j-9.7.0.jar

:: Ensure a temporary build folder exists
rem Checks if local "bin" folder directory does not exist
if not exist "bin" mkdir bin
rem Creates a clean local "bin" directory to store temporary build classes

:: Compile connection and migration classes using the MySQL Connector jar as classpath
rem Launches Java compiler: compiles DbConnection and DbMigration classes with MySQL JAR on classpath
javac -encoding UTF-8 -cp "%MYSQL_JAR%" -d bin src\config\DbConnection.java src\migration\DbMigration.java

if %errorlevel% neq 0 (
    rem Evaluates exit code: checks if javac returned compilation errors during compiler executions
    echo.
    rem Logs spacing newline
    echo [COMPILATION ERROR]: Database migration engine failed to compile.
    rem Logs build failure warning to developer
    echo Ensure JDK 17 is in your PATH and the MySQL Connector jar path is correct.
    rem Logs common remedies for compilation failures
    echo.
    rem Logs spacing newline
    pause
    rem Halts execution to let developer inspect compile errors
    exit /b %errorlevel%
    rem Aborts script execution, forwarding the javac error level
)
rem Ends compilation error conditional block

echo.
rem Logs empty newline spacing
echo ===================================================
rem Logs divider line
echo EXECUTING DATABASE MIGRATION...
rem Logs migration execution status heading
echo ===================================================
rem Logs divider line
echo.
rem Logs spacing empty newline

:: Run the compiled migration class
rem Executes seeder program: runs the compiled migration class, placing "bin" and MySQL Connector jar on the classpath
java -cp "bin;%MYSQL_JAR%;" migration.DbMigration

echo.
rem Logs spacing newline
echo ===================================================
rem Logs divider line
echo INSTALLER PROCESS COMPLETED.
rem Logs installation completed heading
echo ===================================================
rem Logs divider line
echo.
rem Logs spacing newline
pause
rem Pauses execution to let developer inspect seeder completion details
