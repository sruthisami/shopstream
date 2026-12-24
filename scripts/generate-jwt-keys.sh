#!/usr/bin/env bash
# Creates the RSA key pair used to sign (user-service) and verify (all other services) JWTs.
# The keys live outside the repository, in $HOME/.shopstream/. Existing keys are never overwritten.
set -euo pipefail

dir="$HOME/.shopstream"
private_key="$dir/jwt-private.pem"
public_key="$dir/jwt-public.pem"

if [ -e "$private_key" ] || [ -e "$public_key" ]; then
  echo "Refusing to overwrite existing key files in $dir" >&2
  exit 1
fi

mkdir -p "$dir"
chmod 700 "$dir"
umask 077
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$private_key" 2>/dev/null
chmod 600 "$private_key"
openssl pkey -in "$private_key" -pubout -out "$public_key" 2>/dev/null
chmod 644 "$public_key"

echo "JWT_PRIVATE_KEY_FILE=$private_key"
echo "JWT_PUBLIC_KEY_FILE=$public_key"
