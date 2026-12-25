#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Set ANDROID_HOME to Android SDK location}"
sdk="$ANDROID_HOME"
tools="${BUILD_TOOLS:-$sdk/build-tools/35.0.0}"
android_jar="${ANDROID_JAR:-$sdk/platforms/android-35/android.jar}"
src=app/src/main
mkdir -p out
tmp=$(mktemp -d out/compile.XXXXXX)
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$tmp"/{classes,dex,generated}
"$tools/aapt2" compile --dir "$src/res" -o "$tmp/res.zip"
"$tools/aapt2" link -I "$android_jar" --manifest "$src/AndroidManifest.xml" \
  --version-code 1 --version-name 1.0 --java "$tmp/generated" \
  -o "$tmp/base.apk" "$tmp/res.zip"
mapfile -t sources < <(find "$src/java" "$tmp/generated" -name '*.java' -type f)
if command -v javac >/dev/null; then
  javac -source 8 -target 8 -encoding UTF-8 -cp "$android_jar" -d "$tmp/classes" "${sources[@]}"
else
  : "${ECJ_JAR:?Install a JDK or set ECJ_JAR to Eclipse Java compiler}"
  java -jar "$ECJ_JAR" -1.8 -encoding UTF-8 -proc:none -cp "$android_jar" -d "$tmp/classes" "${sources[@]}"
fi
mapfile -t classes < <(find "$tmp/classes" -name '*.class' -type f)
"$tools/d8" --min-api 29 --lib "$android_jar" --output "$tmp/dex" "${classes[@]}"
(cd "$tmp/dex"; zip -q ../base.apk classes.dex)
"$tools/zipalign" -P 16 -f 4 "$tmp/base.apk" "$tmp/aligned.apk"
"$tools/zipalign" -c -P 16 4 "$tmp/aligned.apk"
badging=$("$tools/aapt" dump badging "$tmp/aligned.apk")
grep -Fq "package: name='com.muzzammil.domainshield' versionCode='1' versionName='1.0'" <<< "$badging"
mv "$tmp/aligned.apk" out/DomainShield-unsigned.apk
echo "Unsigned validation artifact created: out/DomainShield-unsigned.apk (not installable)."
