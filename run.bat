@echo off
chcp 65001 >nul
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out

javac -encoding UTF-8 -cp "lib\postgresql-42.7.11.jar" -d out -sourcepath src src\com\vsi\MainApplication.java
if %errorlevel% neq 0 (
    echo Loi bien dich Java!
    pause
    exit /b %errorlevel%
)

java -Dfile.encoding=UTF-8 -cp "out;lib\postgresql-42.7.11.jar" com.vsi.MainApplication
echo.
pause
