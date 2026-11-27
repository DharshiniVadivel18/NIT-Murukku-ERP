@echo off
echo ========================================================
echo  Starting Murukku ERP — Full Local Stack (No Docker)
echo ========================================================
start "Murukku ERP Backend" cmd /k "%~dp0start-backend.bat"
start "Murukku ERP Frontend" cmd /k "%~dp0start-frontend.bat"
echo.
echo Both services are launching in separate windows!
echo Backend will be at:  http://localhost:8080 (Swagger: http://localhost:8080/swagger-ui.html)
echo Frontend will be at: http://localhost:5173
echo.
pause
