#!/usr/bin/env bash
set -e

JFX="/usr/share/openjfx/lib"
MAIN="HELBDroneApp"

javac --module-path /usr/share/openjfx/lib --add-modules=javafx.base,javafx.controls,javafx.fxml,javafx.graphics,javafx.media,javafx.swing,javafx.web HELBDroneApp.java
java --module-path /usr/share/openjfx/lib --add-modules=javafx.base,javafx.controls,javafx.fxml,javafx.graphics,javafx.media,javafx.swing,javafx.web HELBDroneApp
find . -name "*.class" -type f -delete
