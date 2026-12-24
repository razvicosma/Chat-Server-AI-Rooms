#!/bin/bash

if [ -f .env ]; then
  set -a
  source .env
  set +a
else
  echo "Missing .env file"
  exit 1
fi

KEY_STORE=server/serverkeystore.jks
BIN_DIR=bin

echo "[Compiling Java sources into ./$BIN_DIR/]"

mkdir -p $BIN_DIR

javac -d $BIN_DIR model/*.java server/*.java client/*.java

echo "[Starting server...]"

java -cp $BIN_DIR server.Server