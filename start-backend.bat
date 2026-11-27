@echo off
echo ========================================================
echo  Starting Murukku ERP Backend (Spring Boot 3.3.4)
echo  Connected to local PostgreSQL on port 5433
echo ========================================================
cd /d "%~dp0backend"
mvn spring-boot:run
pause
