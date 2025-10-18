@echo off
REM ===============================================
REM PvP Balance Config Installer
REM ===============================================

echo.
echo ===============================================
echo  SMP PvP Balance - Config Installer
echo ===============================================
echo.
echo This script will:
echo  1. Create backups of your current configs
echo  2. Copy the modified configs to your server
echo.
echo IMPORTANT: Make sure your server is STOPPED before running this!
echo.

set /p SERVER_PATH="Enter full path to your server folder (e.g., C:\MinecraftServer): "

if not exist "%SERVER_PATH%" (
    echo ERROR: Server path does not exist!
    pause
    exit /b 1
)

echo.
echo Server path: %SERVER_PATH%
echo.
set /p CONFIRM="Is this correct? (Y/N): "

if /i not "%CONFIRM%"=="Y" (
    echo Installation cancelled.
    pause
    exit /b 0
)

echo.
echo ===============================================
echo  Step 1: Creating backups...
echo ===============================================

REM Create backup folder
set BACKUP_FOLDER=%SERVER_PATH%\config_backup_%date:~-4,4%%date:~-7,2%%date:~-10,2%_%time:~0,2%%time:~3,2%%time:~6,2%
set BACKUP_FOLDER=%BACKUP_FOLDER: =0%
mkdir "%BACKUP_FOLDER%"

REM Backup current configs
if exist "%SERVER_PATH%\config\efiscompat.toml" (
    echo Backing up efiscompat.toml...
    copy "%SERVER_PATH%\config\efiscompat.toml" "%BACKUP_FOLDER%\" >nul
)

if exist "%SERVER_PATH%\serverconfig\irons_spellbooks-server.toml" (
    echo Backing up irons_spellbooks-server.toml...
    copy "%SERVER_PATH%\serverconfig\irons_spellbooks-server.toml" "%BACKUP_FOLDER%\" >nul
)

echo Backups saved to: %BACKUP_FOLDER%

echo.
echo ===============================================
echo  Step 2: Copying modified configs...
echo ===============================================

REM Copy new configs
echo Copying efiscompat.toml...
copy /Y "config\efiscompat.toml" "%SERVER_PATH%\config\" >nul

echo Copying irons_spellbooks-server.toml...
copy /Y "serverconfig\irons_spellbooks-server.toml" "%SERVER_PATH%\serverconfig\" >nul

echo.
echo ===============================================
echo  Installation Complete!
echo ===============================================
echo.
echo Modified configs have been installed.
echo Backups are in: %BACKUP_FOLDER%
echo.
echo NEXT STEPS:
echo  1. Start your Minecraft server
echo  2. Test in arena (1v1 PvP)
echo  3. Check CHANGES_SUMMARY.txt for expected results
echo.
echo To rollback: Copy files from backup folder back to server
echo.
pause
