@echo off
rem Compila la version .NET (Windows). Requiere .NET SDK 10.
setlocal
cd /d "%~dp0"
dotnet build AlcampoSearch\AlcampoSearch.csproj -c Release
if errorlevel 1 exit /b 1
echo Compilado en AlcampoSearch\bin\Release\net10.0\
echo Prueba: AlcampoSearch\bin\Release\net10.0\AlcampoSearch.exe "Monforte"
