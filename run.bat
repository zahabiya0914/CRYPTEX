@echo off
setlocal
cd /d "%~dp0"

if not exist out mkdir out
javac --release 21 -encoding UTF-8 -d out -sourcepath src src\com\cryptex\Main.java tests\com\cryptex\AllTests.java
if errorlevel 1 exit /b %errorlevel%

if /I "%~1"=="test" goto runTests
java -cp out com.cryptex.Main
exit /b %errorlevel%

:runTests
java -cp out com.cryptex.AllTests
exit /b %errorlevel%