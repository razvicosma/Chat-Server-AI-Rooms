#!/bin/bash
# Creates what the repository leaves out: a self-signed TLS key, the .env file and a demo user list.
set -e
cd "$(dirname "$0")"

if [ -f .env ]; then
  echo "Already set up. Delete .env to start again."
  exit 0
fi

PASS=$(openssl rand -hex 16)
rm -f server/serverkeystore.jks client/clienttruststore.jks server/server.cer

keytool -genkeypair -alias chat -keyalg RSA -keysize 2048 -validity 365 -dname "CN=localhost" \
  -storetype JKS -keystore server/serverkeystore.jks -storepass "$PASS" -keypass "$PASS" 2>/dev/null
keytool -exportcert -alias chat -keystore server/serverkeystore.jks -storepass "$PASS" -file server/server.cer 2>/dev/null
keytool -importcert -noprompt -alias chat -file server/server.cer \
  -storetype JKS -keystore client/clienttruststore.jks -storepass "$PASS" 2>/dev/null

cat > .env <<ENV
KEY_STORE=server/serverkeystore.jks
TRUST_STORE=client/clienttruststore.jks
SERVER_KEY=$PASS
ENV
chmod 600 .env

[ -f server/users.txt ] || printf 'alice:alice\nbob:bob\n' > server/users.txt
echo "Ready. Demo users: alice / alice and bob / bob."
