#!/bin/bash
# Builds SC4J with SC2 controls and installs it into a folder of its own. Linux only; needs JDK 25 and a StarCraft: Remastered installation.
#   sc2/install.sh [--data <StarCraft folder>] [--to <install folder>] [--cartooned]
set -euo pipefail
repo="$(cd "$(dirname "$(readlink -f "$0")")/.." && pwd)"
out="$HOME/Games/starcraft-sc2"; data=""; skin=default

while [ $# -gt 0 ]; do
  case "$1" in
    --data) data="${2:?--data needs a folder}"; shift 2 ;;
    --to) out="${2:?--to needs a folder}"; shift 2 ;;
    --cartooned) skin=carbot; shift ;;
    *) sed -n '2,3s/^# *//p' "$0"; exit 2 ;;
  esac
done

if [ -z "$data" ]; then
  # Only the usual places of Lutris, Wine, Bottles and Steam: no search through the whole home folder.
  for prefix in "$HOME"/Games/* "$HOME/.wine" "$HOME"/.local/share/bottles/bottles/* \
                "$HOME"/.var/app/com.usebottles.bottles/data/bottles/bottles/* "$HOME"/.steam/steam/steamapps/compatdata/*/pfx; do
    for folder in "$prefix/drive_c/Program Files (x86)/StarCraft" "$prefix/drive_c/Program Files/StarCraft"; do
      if [ -z "$data" ] && [ -f "$folder/.build.info" ]; then data="$folder"; fi
    done
  done
fi

[ -f "$data/.build.info" ] || { echo "No StarCraft: Remastered found. Give its folder: sc2/install.sh --data '/path/to/StarCraft'" >&2; exit 1; }
data="$(readlink -f "$data")"

java=""
for candidate in "${JAVA_HOME:-/nonexistent}/bin/java" /usr/lib/jvm/*25*/bin/java "$(command -v java || true)"; do
  if [ -z "$java" ] && [ -x "$candidate" ] && "$candidate" -version 2>&1 | grep -q 'version "25'; then java="$(readlink -f "$candidate")"; fi
done
[ -n "$java" ] || { echo "JDK 25 not found. Install it or set JAVA_HOME." >&2; exit 1; }

if pgrep -f -- "--mod $out/scr.jar" > /dev/null; then echo "Close the game first." >&2; exit 1; fi

echo "StarCraft: $data"
(cd "$repo" && JAVA_HOME="$(dirname "$(dirname "$java")")" ./gradlew --console=plain -q sc2Runtime)

mkdir -p "$out/game" "$out/tmp"
out="$(cd "$out" && pwd)"
# Only the program folders are replaced; game/ holds the saves, replays and settings.
for part in lib natives script-natives; do rm -rf "${out:?}/$part"; cp -r "$repo/build/sc2-runtime/$part" "$out/$part"; done
cp "$repo/build/sc2-runtime/scr.jar" "$out/scr.jar"

# The engine checks the mod's required game folder setting before the game reads --data; without it, the game does not start.
settings="$out/game/userdata/shared-settings.json"
if [ ! -e "$settings" ]; then
  mkdir -p "$out/game/userdata"
  value="${data//\\/\\\\}"; value="${value//\"/\\\"}"
  printf '{\n  "format": 1,\n  "values": {"starcraft-remastered": "%s"}\n}\n' "$value" > "$settings"
fi

{
  echo '#!/bin/bash'
  echo '# NATIVE=1 plays with the original controls; SKIN=default, SKIN=carbot (StarCraft: Cartooned) or SKIN=presale chooses the graphics.'
  printf 'java="${SC2_JAVA:-%s}"\ndata="${STARCRAFT:-%s}"\nskin="${SKIN:-%s}"\n' "$java" "$data" "$skin"
  cat "$repo/sc2/start-body.sh"
} > "$out/start.sh"
chmod +x "$out/start.sh"

desktop="$out/StarCraft-SC2.desktop"
printf '[Desktop Entry]\nType=Application\nName=StarCraft (SC2 controls)\nExec="%s/start.sh"\nPath=%s\nTerminal=false\nCategories=Game;\n' "$out" "$out" > "$desktop"
chmod +x "$desktop"
echo "Installed. Start: $out/start.sh"
