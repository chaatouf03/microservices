@echo off
echo ========================================
echo Building all Maven projects...
echo ========================================

echo.
echo Building eurika...
cd eurika
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo ERROR: Failed to build eurika
    cd ..
    exit /b 1
)
cd ..

echo.
echo Building gateway...
cd gateway
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo ERROR: Failed to build gateway
    cd ..
    exit /b 1
)
cd ..

echo.
echo Building user...
cd user
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo ERROR: Failed to build user
    cd ..
    exit /b 1
)
cd ..

echo.
echo Building book...
cd book
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo ERROR: Failed to build book
    cd ..
    exit /b 1
)
cd ..

echo.
echo Building emprunter...
cd emprunter
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo ERROR: Failed to build emprunter
    cd ..
    exit /b 1
)
cd ..

echo.
echo Building notification...
cd notification
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo ERROR: Failed to build notification
    cd ..
    exit /b 1
)
cd ..

echo.
echo ========================================
echo All projects built successfully!
echo ========================================
echo.
echo You can now run: docker-compose up --build
