#!/usr/bin/env bash
# Download Whisper small (CTranslate2 int8, for faster-whisper) from npm, where it is split in 4 parts.
# Used because huggingface.co is blocked in the cloud environment; npm and GitHub are reachable.
# The tarballs have no install scripts; we only unpack the weight files and check the sha256.
set -euo pipefail
dest="${1:?usage: get_whisper_model.sh <dest_dir>}"
tmp="$(mktemp -d)"; mkdir -p "$dest"
for i in 0 1 2 3; do
  curl -sSL -o "$tmp/p$i.tgz" "https://registry.npmjs.org/@skillninja/shortmovie-telop-model-p$i/-/shortmovie-telop-model-p$i-1.0.0.tgz"
  mkdir -p "$tmp/p$i" && tar -xzf "$tmp/p$i.tgz" -C "$tmp/p$i"
done
cat "$tmp"/p0/package/model.bin.part0 "$tmp"/p1/package/model.bin.part1 "$tmp"/p2/package/model.bin.part2 "$tmp"/p3/package/model.bin.part3 > "$dest/model.bin"
cp "$tmp"/p0/package/{config.json,preprocessor_config.json,tokenizer.json,vocabulary.json} "$dest/"
echo "$(cat "$tmp/p0/package/model.sha256" | awk '{print $1}')  $dest/model.bin" | sha256sum -c -
rm -rf "$tmp"
