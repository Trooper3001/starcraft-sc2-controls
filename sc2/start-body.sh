d="$(cd "$(dirname "$(readlink -f "$0")")" && pwd)"
[ -d "$data" ] || { echo "StarCraft folder not found: $data (set STARCRAFT=/path)" >&2; exit 1; }
controls=true; [ "${NATIVE:-}" = 1 ] && controls=false
n="$d/natives"

# The map list shows only the game's own folder: link StarCraft's maps into it.
maps="$d/game/userdata/mods/scr/maps"; mkdir -p "$maps"
[ -e "$maps/StarCraft" ] || [ ! -d "$data/Maps" ] || ln -sfn "$data/Maps" "$maps/StarCraft"

# A native Wayland window may never appear, so the game runs through XWayland when there is an X display. WAYLAND=1 keeps Wayland.
[ "${WAYLAND:-}" = 1 ] || [ -z "${DISPLAY:-}" ] || { unset WAYLAND_DISPLAY; export XDG_SESSION_TYPE=x11; }

exec "$java" -Dsc2.controls=$controls -Djava.library.path="$n" \
  -Dorg.bytedeco.javacpp.cacheLibraries=false -Dorg.bytedeco.javacpp.cachedir="$d/tmp/javacpp" -Dorg.bytedeco.javacpp.pathsFirst=true \
  -Dorg.bytedeco.javacpp.platform.linkpath="$n" -Dorg.bytedeco.javacpp.platform.preloadpath="$n" \
  -Dorg.fogofwarlabs.llama.librarypath="$n" -Dorg.fogofwarlabs.sc4j.wasmtime.librarypath="$d/script-natives" \
  -Dorg.lwjgl.librarypath="$n" -Dorg.lwjgl.system.SharedLibraryExtractPath="$d/tmp/natives" \
  --enable-native-access=ALL-UNNAMED -XX:-UsePerfData -Dfile.encoding=UTF-8 -Djava.io.tmpdir="$d/tmp" \
  -cp "$d/lib/*" org.fogofwarlabs.sc4j.runtime.RuntimeMain --mod "$d/scr.jar" --install "$d/game" ${RUNTIME_ARGS:-} -- --data "$data" --hd-skin "$skin" "$@"
