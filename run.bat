@echo off
if "%PATH_TO_FX%"=="" (echo Set PATH_TO_FX to the JavaFX lib folder first & exit /b 1)
if not exist out mkdir out
javac --module-path "%PATH_TO_FX%" --add-modules javafx.controls -d out src\clubhub\*.java src\pulsearena\*.java || exit /b 1
java --module-path "%PATH_TO_FX%" --add-modules javafx.controls -cp out;resources pulsearena.PulseArenaApp %*
