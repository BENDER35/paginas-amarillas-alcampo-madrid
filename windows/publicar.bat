@echo off
rem Publica un ejecutable Windows autocontenido (no necesita .NET instalado): win-x64, un solo .exe
rem Uso: windows\publicar.bat
setlocal
cd /d "%~dp0"
dotnet publish AlcampoSearch\AlcampoSearch.csproj -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true -o publish\win-x64
if errorlevel 1 exit /b 1
copy /Y ..\datos\alcampo_madrid.csv publish\win-x64\alcampo_madrid.csv >nul
echo Publicado en windows\publish\win-x64\AlcampoSearch.exe
echo (alcampo_madrid.csv viaja junto al .exe; tambien se busca en ..\datos\)
