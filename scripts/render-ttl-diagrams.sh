#!/usr/bin/env bash
# Paint the current branch into docs/ttl-iec-symbols/compare-30x/after.
# The script still calls renderTtlDiagrams. The frames are the list gates().
# Usage:
#   ./scripts/render-ttl-diagrams.sh
#   ./scripts/render-ttl-diagrams.sh path/to/dir
#   ./scripts/render-ttl-diagrams.sh path/to/dir 8
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
gradle_args=(renderTtlDiagrams --offline)
if [[ $# -ge 1 ]]; then
  gradle_args+=("-PttlDiagramDir=$1")
fi
if [[ $# -ge 2 ]]; then
  gradle_args+=("-PttlDiagramScale=$2")
fi
exec ./gradlew "${gradle_args[@]}"
