@echo off
setlocal
set "PROJECT_DIR=%~dp0"
if not defined MODELIO_HOME set "MODELIO_HOME=C:\Users\hp\modelio\Modelio Open Source 5.4"
if not defined JDK_BIN set "JDK_BIN=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin"
if not exist "%MODELIO_HOME%\plugins\org.modelio.platform.api_5.4.1.202312011635.jar" (
  echo Modelio 5.4 not found at "%MODELIO_HOME%". Set MODELIO_HOME and retry.
  exit /b 1
)
if not exist "%JDK_BIN%\javac.exe" (
  echo JDK compiler not found at "%JDK_BIN%". Set JDK_BIN and retry.
  exit /b 1
)
set "BUILD=%PROJECT_DIR%build"
set "PKG=%BUILD%\package\FSMAccessibilite"
if exist "%BUILD%" rmdir /s /q "%BUILD%"
mkdir "%BUILD%\classes"
mkdir "%PKG%\bin"
dir /s /b "%PROJECT_DIR%src\*.java" > "%BUILD%\sources.txt"
"%JDK_BIN%\javac.exe" --release 11 -encoding UTF-8 -classpath "%MODELIO_HOME%\plugins\*" -d "%BUILD%\classes" @"%BUILD%\sources.txt"
if errorlevel 1 exit /b 1
"%JDK_BIN%\jar.exe" --create --file "%PKG%\bin\fsm-accessibilite-module.jar" -C "%BUILD%\classes" .
if errorlevel 1 exit /b 1
copy /y "%PROJECT_DIR%resources\module.xml" "%PKG%\module.xml" >nul
copy /y "%PROJECT_DIR%resources\module.properties" "%PKG%\module.properties" >nul
copy /y "%PROJECT_DIR%resources\module_fr.properties" "%PKG%\module_fr.properties" >nul
"%JDK_BIN%\jar.exe" --create --file "%BUILD%\FSMAccessibilite_0.1.00.jmdac" -C "%BUILD%\package" .
if errorlevel 1 exit /b 1
echo Module cree : "%BUILD%\FSMAccessibilite_0.1.00.jmdac"
endlocal
