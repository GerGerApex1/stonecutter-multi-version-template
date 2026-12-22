#!/usr/bin/env bash
set -euo pipefail

if [[ $# -lt 3 ]]; then
	echo "Usage: $0 <group> <mod_id> <mod_name> [author]"
	echo "Example: $0 me.yourname coolmod \"CoolMod\" \"YourName\""
	exit 1
fi

NEW_GROUP="$1"
NEW_ID="$2"
NEW_NAME="$3"
NEW_AUTHOR="${4:-YourName}"

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROPS_FILE="$REPO_ROOT/gradle.properties"

OLD_GROUP=$(grep '^mod.group=' "$PROPS_FILE" | cut -d'=' -f2 | tr -d '\r')
OLD_ID=$(grep '^mod.id=' "$PROPS_FILE" | cut -d'=' -f2 | tr -d '\r')
OLD_PKG="${OLD_GROUP}.${OLD_ID}"
NEW_PKG="${NEW_GROUP}.${NEW_ID}"

echo "Initializing Kotlin template: ${OLD_PKG} -> ${NEW_PKG} (${NEW_NAME})"

sed -i.bak \
	-e "s|^mod\.id=.*|mod.id=${NEW_ID}|" \
	-e "s|^mod\.name=.*|mod.name=${NEW_NAME}|" \
	-e "s|^mod\.group=.*|mod.group=${NEW_GROUP}|" \
	-e "s|^mod\.authors=.*|mod.authors=${NEW_AUTHOR}|" \
	"$PROPS_FILE"
rm -f "${PROPS_FILE}.bak"

RES_DIR="$REPO_ROOT/modloaders/src/main/resources"
for suffix in ".mixins.json" ".accesswidener" ".official.accesswidener"; do
	if [[ -f "$RES_DIR/${OLD_ID}${suffix}" && "$OLD_ID" != "$NEW_ID" ]]; then
		mv "$RES_DIR/${OLD_ID}${suffix}" "$RES_DIR/${NEW_ID}${suffix}"
	fi
done

for module in common modloaders; do
	for lang in kotlin java; do
		SRC_ROOT="$REPO_ROOT/$module/src/main/$lang"
		[[ -d "$SRC_ROOT" ]] || continue

		find "$SRC_ROOT" \( -name "*.kt" -o -name "*.java" \) -type f | while read -r src_file; do
			sed -i.bak \
				-e "s|${OLD_PKG//./\\.}|${NEW_PKG}|g" \
				-e "s|${OLD_ID}\\$|${NEW_ID}\$|g" \
				"$src_file"
			rm -f "${src_file}.bak"
		done

		OLD_DIR="$SRC_ROOT/${OLD_PKG//.//}"
		NEW_DIR="$SRC_ROOT/${NEW_PKG//.//}"
		if [[ -d "$OLD_DIR" && "$OLD_DIR" != "$NEW_DIR" ]]; then
			TMP_DIR="$REPO_ROOT/.tmp_pkg_move_${module}_${lang}"
			rm -rf "$TMP_DIR"
			mv "$OLD_DIR" "$TMP_DIR"
			mkdir -p "$(dirname "$NEW_DIR")"
			mv "$TMP_DIR" "$NEW_DIR"
		fi
	done
done

echo "Template initialized successfully! Run './gradlew build' to verify."
