@echo off
echo ============================================
echo    Cafe POS System - Compile and Run
echo ============================================
echo.

:: Check for lib folder
if not exist "lib\*.jar" (
    echo [ERROR] Missing JAR files in lib/ folder!
    echo Please download the required JAR files first.
    pause
    exit /b 1
)

:: Clean old compiled files
echo [1/3] Cleaning old compiled files...
if exist "bin" rd /s /q bin
mkdir bin

:: Compile all Java files
echo [2/3] Compiling source files...
javac -encoding UTF-8 -cp "lib\*" -d bin src\com\posapp\util\*.java src\com\posapp\model\*.java src\com\posapp\dao\*.java src\com\posapp\dao\impl\*.java src\com\posapp\controller\*.java src\com\posapp\view\*.java src\com\posapp\view\panels\*.java src\com\posapp\view\dialogs\*.java src\com\posapp\view\components\*.java src\com\posapp\Main.java src\com\posapp\AppContext.java

if %errorlevel% neq 0 (
    echo.
    echo ============================================
    echo   COMPILATION FAILED! See errors above.
    echo ============================================
    pause
    exit /b 1
)

echo    Compilation successful!

:: Copy icon resources into runtime classpath
if exist "src\icons" xcopy /E /I /Y "src\icons" "bin\icons\" >nul

echo [3/3] Starting Cafe POS System...
echo ============================================
echo.

java -cp "bin;lib\*" com.posapp.Main

pause