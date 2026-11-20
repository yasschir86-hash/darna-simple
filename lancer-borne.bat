@echo off
cd /d %~dp0
javac -encoding UTF-8 -d out src\*.java || (pause & exit /b)
start "" javaw -cp out Borne
