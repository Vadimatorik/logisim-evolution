#!/usr/bin/env bash
# Paint every TTL internal diagram from scratch.
# The output directory is removed first. The default is 30× into
# docs/ttl-iec-symbols/compare-30x/after.
# Usage:
#   ./scripts/render-ttl-diagrams.sh
#   ./scripts/render-ttl-diagrams.sh path/to/dir
#   ./scripts/render-ttl-diagrams.sh path/to/dir 8
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
out=${1:-docs/ttl-iec-symbols/compare-30x/after}
scale=${2:-30}
rm -rf "$out"
if [[ $out != /* ]]; then
  out=$root/$out
fi
exec ./gradlew renderTtlDiagrams --offline "-PttlDiagramDir=$out" "-PttlDiagramScale=$scale"
