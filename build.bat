@echo off
title AutoFish Mod Builder
echo.
echo  ╔══════════════════════════════════╗
echo  ║     AutoFish Mod Builder         ║
echo  ║     Fabric 1.21.1                ║
echo  ╚══════════════════════════════════╝
echo.

:: ตรวจ Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] ไม่พบ Java! ดาวน์โหลดได้ที่ https://adoptium.net
    pause & exit /b 1
)
echo [OK] พบ Java แล้ว

:: ดาวน์โหลด Gradle Wrapper jar
if not exist "gradle\wrapper\gradle-wrapper.jar" (
    echo [INFO] กำลัง download Gradle Wrapper...
    curl -L -o "gradle\wrapper\gradle-wrapper.jar" ^
      "https://github.com/gradle/gradle/raw/v8.10.0/gradle/wrapper/gradle-wrapper.jar"
    if errorlevel 1 (
        echo [ERROR] download Gradle Wrapper ไม่ได้ ตรวจสอบ internet
        pause & exit /b 1
    )
)

echo [INFO] กำลัง build... (ครั้งแรกอาจใช้เวลา 3-5 นาที)
echo.

call gradlew.bat build
if errorlevel 1 (
    echo.
    echo [ERROR] Build ไม่สำเร็จ! ดู error ด้านบน
    pause & exit /b 1
)

echo.
echo  ╔══════════════════════════════════╗
echo  ║  BUILD สำเร็จ!                   ║
echo  ║  ไฟล์อยู่ที่: build\libs\        ║
echo  ╚══════════════════════════════════╝
echo.
echo  วิธีใช้: วาง AutoFish-1.0.0.jar ใน .minecraft\mods\
echo.

:: เปิดโฟลเดอร์ output
if exist "build\libs" start "" "build\libs"

pause
