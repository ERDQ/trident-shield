#!/usr/bin/env bash
# Builds without Gradle: Minecraft 26.x ships unobfuscated, so javac can compile against the game jar.
# Needs a Prism Launcher instance named after the Minecraft version, with Fabric API in its mods folder.
# Usage: MC=26.3 ./build.sh      (PRISM and JDK can be overridden)
set -euo pipefail
cd "$(dirname "$0")"
MC=${MC:-26.3}; PRISM=${PRISM:-$HOME/.local/share/PrismLauncher}; JDK=${JDK:-$PRISM/java/java-runtime-epsilon}
OUT=build/trident-shield-1.5.0+$MC.jar
TMP=$(mktemp -d); trap 'command rm -rf "$TMP"' EXIT
unzip -qo "$(ls "$PRISM/instances/$MC"/minecraft/mods/fabric-api-*.jar | head -1)" 'META-INF/jars/*' -d "$TMP/fapi"
CP=$PRISM/libraries/com/mojang/minecraft/$MC/minecraft-$MC-client.jar:$(find "$TMP/fapi" "$PRISM/libraries" -name "*.jar" ! -path "*/com/mojang/minecraft/*" | tr "\n" ":")
mkdir -p build "$TMP/out"; cp res/* "mc$MC"/res/* LICENSE "$TMP/out/"
sed -i "s/@MC@/$MC/" "$TMP/out/fabric.mod.json"
nice -n 19 "$JDK/bin/javac" -J-Xmx400m -proc:none -encoding UTF-8 --release 25 -cp "$CP" -d "$TMP/out" $(find src "mc$MC/src" -name '*.java')
"$JDK/bin/jar" --create --file "$OUT" -C "$TMP/out" .
echo "$OUT"
