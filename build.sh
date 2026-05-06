#!/bin/bash
echo ""
echo " ╔══════════════════════════════════╗"
echo " ║     AutoFish Mod Builder         ║"
echo " ║     Fabric 1.21.1                ║"
echo " ╚══════════════════════════════════╝"
echo ""

# ตรวจ Java
if ! java -version &>/dev/null; then
    echo "[ERROR] ไม่พบ Java! ติดตั้งด้วย: sudo apt install openjdk-21-jdk"
    exit 1
fi
echo "[OK] พบ Java แล้ว"

# ดาวน์โหลด Gradle Wrapper jar
if [ ! -f "gradle/wrapper/gradle-wrapper.jar" ]; then
    echo "[INFO] กำลัง download Gradle Wrapper..."
    curl -L -o "gradle/wrapper/gradle-wrapper.jar" \
      "https://github.com/gradle/gradle/raw/v8.10.0/gradle/wrapper/gradle-wrapper.jar"
fi

chmod +x gradlew
echo "[INFO] กำลัง build..."
./gradlew build

if [ $? -eq 0 ]; then
    echo ""
    echo " ╔══════════════════════════════════╗"
    echo " ║  BUILD สำเร็จ!                   ║"
    echo " ║  ไฟล์อยู่ที่: build/libs/        ║"
    echo " ╚══════════════════════════════════╝"
    echo " วาง AutoFish-1.0.0.jar ใน ~/.minecraft/mods/"
    ls -lh build/libs/*.jar 2>/dev/null
else
    echo "[ERROR] Build ไม่สำเร็จ"
    exit 1
fi
