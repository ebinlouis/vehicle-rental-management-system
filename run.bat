@echo off
javac -cp ".;lib/ojdbc11.jar" main/*.java ui/*.java db/*.java
java -cp ".;lib/ojdbc11.jar" main.Main
pause