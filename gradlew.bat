@ECHO OFF
SETLOCAL

SET DIR=%~dp0
SET APP_BASE_NAME=%~n0
SET APP_HOME=%DIR%
SET WRAPPER_JAR=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar
SET WRAPPER_BASE64=%WRAPPER_JAR%.base64

IF NOT EXIST "%WRAPPER_JAR%" IF EXIST "%WRAPPER_BASE64%" (
  powershell -NoLogo -NoProfile -Command "Try { [IO.File]::WriteAllBytes('%WRAPPER_JAR%', [Convert]::FromBase64String((Get-Content -LiteralPath '%WRAPPER_BASE64%' -Raw))) } Catch { Exit 1 }" >NUL 2>&1
  IF ERRORLEVEL 1 (
    certutil -f -decode "%WRAPPER_BASE64%" "%WRAPPER_JAR%" >NUL 2>&1
  )
  IF NOT EXIST "%WRAPPER_JAR%" (
    ECHO gradle-wrapper.jar отсутствует и не удалось восстановить его из base64.
    ECHO Запустите ^"gradle wrapper^" вручную, чтобы пересоздать файл.
    EXIT /B 1
  )
)

SET CLASSPATH=%WRAPPER_JAR%

SET DEFAULT_JVM_OPTS=

java %DEFAULT_JVM_OPTS% %GRADLE_OPTS% -Dorg.gradle.appname=%APP_BASE_NAME% -classpath %CLASSPATH% org.gradle.wrapper.GradleWrapperMain %*
