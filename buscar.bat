@echo off
rem Paginas Amarillas de los Alcampo de Madrid - lanzador Windows (.NET)
rem Uso: buscar.bat "Monforte"   buscar.bat --tipo hipermercado
setlocal
cd /d "%~dp0"
dotnet run --project windows\AlcampoSearch\AlcampoSearch.csproj -- %*
exit /b %ERRORLEVEL%
