#!/bin/sh
# Lightweight Maven bootstrap for Unix-like systems.
VERSION="3.9.9"
BASE="$HOME/.m2/wrapper/dists"
HOME_DIR="$BASE/apache-maven-$VERSION"
if [ ! -x "$HOME_DIR/bin/mvn" ]; then
  mkdir -p "$BASE"
  ARCHIVE="${TMPDIR:-/tmp}/apache-maven-$VERSION-bin.tar.gz"
  curl -fL "https://archive.apache.org/dist/maven/maven-3/$VERSION/binaries/apache-maven-$VERSION-bin.tar.gz" -o "$ARCHIVE" || exit 1
  tar -xzf "$ARCHIVE" -C "$BASE" || exit 1
fi
exec "$HOME_DIR/bin/mvn" "$@"
