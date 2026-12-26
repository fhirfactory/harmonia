#!/usr/bin/env bash
# Build outside the checkout. Only the cache of public dependencies persists.
set -euo pipefail
cd "$(dirname "$0")"
umask 077
export CACHE="${MESH_CACHE:-$HOME/.cache/mesh-poc}"
mkdir -p "$CACHE"
export WORK="$(mktemp -d /tmp/mesh-test.XXXXXXXX)"
trap 'python3 -c "import os, shutil; shutil.rmtree(os.environ[\"WORK\"])"' EXIT
export CLASSPATH="$WORK"
while IFS=: read -r group artifact version; do
    path="${group//.//}/$artifact/$version/$artifact-$version.jar"
    file="$HOME/.m2/repository/$path"
    if [[ ! -s "$file" ]]; then
        file="$CACHE/$artifact-$version.jar"
        if [[ ! -s "$file" ]]; then
            curl -fsSL --max-time 30 "https://repo.maven.apache.org/maven2/$path" -o "$WORK/download"
            mv "$WORK/download" "$file"
        fi
    fi
    CLASSPATH+=":$file"
done < dependencies.txt
wheel="$CACHE/cbor.whl"
if [[ ! -s "$wheel" ]]; then
    curl -fsSL --max-time 30 https://files.pythonhosted.org/packages/cf/cb/70751377d94112001d46c311b5c40b45f34863dfa78a6bc71b71f40c8c7f/cbor2-5.6.5-cp312-cp312-manylinux_2_17_x86_64.manylinux2014_x86_64.whl -o "$wheel"
fi
echo "38886c41bebcd7dca57739439455bce759f1e4c551b511f618b8e9c1295b431b  $wheel" | sha256sum --status -c -
unzip -q "$wheel" -d "$WORK"
export PYTHONPATH="$WORK"
java -version 2>&1 | head -1
javac -version
timeout 30 javac --release 21 -d "$WORK" *.java
timeout 20 python3 fixtures.py
timeout -k 5 150 python3 -u exercise.py
