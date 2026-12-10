#!/bin/bash
# Nova Browser 1.0.5 — build khong Gradle: aapt2 + javac + d8 + zipalign + apksigner
# Nha phat trien: LongBuSa — Telegram: @longbusa
# Yeu cau: JDK 21 (tools/jdk-21.0.13.1+2), android.jar API 34 (tools/android.jar),
# build-tools android-14 (aapt2, d8, apksigner, zipalign).
set -e
cd "$(dirname "$0")"

JDK="tools/jdk-21.0.13.1+2"
export PATH="$PWD/$JDK/bin:$PATH"
BT="$HOME/workspace/builds/PTG_LongBusa_Cleaned/micubase/tools/android-14"
ANDROID_JAR="tools/android.jar"
OUT="NovaBrowser-v1.0.5.apk"
KEYSTORE="nova-release.keystore"

# 1. Icon launcher: file PNG la nhi phan nen khong day len GitHub qua snapshot;
# repo chi chua ban base64 o goc repo (ic_launcher.png.b64). Giai ma lai neu PNG chua co.
if [ ! -f res/mipmap-xxxhdpi/ic_launcher.png ] && [ -f ic_launcher.png.b64 ]; then
  base64 -d ic_launcher.png.b64 > res/mipmap-xxxhdpi/ic_launcher.png
fi

# 2. Keystore moi rieng cho Nova (khong dung lai keystore PTG)
# Mat khau keystore KHONG viet cung trong file nay (de khong lo len repo cong
# khai): doc tu bien moi truong NOVA_KEYSTORE_PASS, neu khong co thi tu file
# keystore.pass (local, co trong .gitignore); neu chua co keystore thi tu sinh
# mat khau ngau nhien va luu vao keystore.pass.
if [ -n "$NOVA_KEYSTORE_PASS" ]; then
  STOREPASS="$NOVA_KEYSTORE_PASS"
elif [ -f keystore.pass ]; then
  STOREPASS="$(cat keystore.pass)"
else
  STOREPASS="$(head -c 16 /dev/urandom | base64 | tr -d '/+=' | head -c 16)"
  printf '%s' "$STOREPASS" > keystore.pass
  chmod 600 keystore.pass
fi
if [ ! -f "$KEYSTORE" ]; then
  "$JDK/bin/keytool" -genkeypair -v -keystore "$KEYSTORE" -alias nova \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$STOREPASS" -keypass "$STOREPASS" \
    -dname "CN=LongBuSa, O=Nova Browser, C=VN"
fi

# 3. Bien dich resource -> APK chua ky + R.java
rm -rf build && mkdir -p build/gen build/obj build/dex
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/app-unsigned.apk \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --java build/gen \
  --min-sdk-version 24 --target-sdk-version 34 \
  --version-code 6 --version-name 1.0.5 \
  build/res.zip

# 4. Bien dich Java (khong thu vien ngoai, chi android.jar)
# -source 15 (tu 1.0.5) RIENG CHO MainActivity.java + IncognitoActivity.java:
# can cho text block cua NOVA_TRANSLATE_JS (Java 15+); text block chi la cu
# phap, class bien dich ra van la String thuong nen d8 doc binh thuong. Cac
# file khac giu -source 8 nhu cu. Khong dung -bootclasspath o lenh thu 2
# (javac 21 cam voi target >= 9); chi canh bao "system modules path not
# set", khong anh huong build.
find src -name "*.java" | grep -v -e "MainActivity.java" -e "IncognitoActivity.java" > build/sources.txt
"$JDK/bin/javac" -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d build/obj @build/sources.txt -cp build/gen
"$JDK/bin/javac" -source 15 -target 15 \
  -d build/obj -cp "build/obj:build/gen:$ANDROID_JAR" src/vn/vxnqr/nova/MainActivity.java src/vn/vxnqr/nova/IncognitoActivity.java

# 5. DEX (single dex, khong multi-dex)
# javac 21 sinh MethodParameters ten null cho param synthetic -> d8 NPE, go truoc
python3 strip_mp.py build/obj
"$BT/d8" --release --output build/dex --min-api 24 --lib "$ANDROID_JAR" $(find build/obj -name "*.class")

# 6. Dong goi dex vao APK (jar da co trong PATH nho export o tren)
cp build/app-unsigned.apk build/app.apk
(cd build/dex && jar uf ../app.apk classes.dex)

# 7. Zipalign + ky
"$BT/zipalign" -f -p 4 build/app.apk build/app-aligned.apk
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$STOREPASS" --key-pass "pass:$STOREPASS" \
  --out "$OUT" build/app-aligned.apk

# 8. Kiem chung
"$BT/apksigner" verify --verbose "$OUT"
ls -l "$OUT"
echo "--- Kich thuoc APK (byte) ---"
stat -c %s "$OUT"
