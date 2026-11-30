#!/bin/sh
# Usage: PATH_TO_FX=/path/to/javafx-sdk/lib ./run.sh
: "${PATH_TO_FX:?Set PATH_TO_FX to the JavaFX lib folder}"
mkdir -p out
javac --module-path "$PATH_TO_FX" --add-modules javafx.controls -d out src/clubhub/*.java src/pulsearena/*.java || exit 1
java --module-path "$PATH_TO_FX" --add-modules javafx.controls -cp out:resources pulsearena.PulseArenaApp "$@"
