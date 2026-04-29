@echo off

echo Compiling...
javac -cp "lib\*" -d bin src\com\posapp\Main.java src\com\posapp\AppContext.java src\com\posapp\controller\*.java src\com\posapp\dao\*.java src\com\posapp\dao\impl\*.java src\com\posapp\model\*.java src\com\posapp\util\*.java src\com\posapp\view\*.java src\com\posapp\view\components\*.java src\com\posapp\view\dialogs\*.java src\com\posapp\view\panels\*.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Running...
java -cp "bin;lib\*" com.posapp.Main

pause