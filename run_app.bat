@echo off
echo Compiling Java files...
javac --release 8 -cp "mysql-connector-java-8.0.33.jar" *.java
if %errorlevel% neq 0 (
    echo Compilation failed.
    pause
    exit /b 1
)
echo Compilation successful.
echo Running Student Registration Form...
java -cp ".;mysql-connector-java-8.0.33.jar" StudentRegistration
pause
