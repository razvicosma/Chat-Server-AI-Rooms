#!/bin/bash

if [ -f .env ]; then
  set -a
  source .env
  set +a
else
  echo "Missing .env file"
  exit 1
fi

TRUST_STORE=client/clienttruststore.jks
BIN_DIR=bin

echo "[Compiling Java sources into ./$BIN_DIR/]"

mkdir -p $BIN_DIR

javac -d $BIN_DIR model/*.java server/*.java client/*.java

echo "[Starting client...]"
java -cp $BIN_DIR client.Client

