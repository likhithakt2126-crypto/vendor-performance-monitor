@echo off
setlocal

set DIR=%~dp0
set MAVEN_PROJECTBASEDIR=%DIR:~0,-1%

set JAVA_CMD=%JAVA_HOME%\bin\java.exe
if not defined JAVA_HOME (
  set JAVA_CMD=C:\Program Files\Java\jdk-17\bin\java.exe
)

"%JAVA_CMD%" -Dmaven.multiModuleProjectDirectory="%MAVEN_PROJECTBASEDIR%" -cp "%DIR%\.mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain %*
