#!/usr/bin/env bash
set -euo pipefail
: "${MONGO_REPLICA_KEY:?MONGO_REPLICA_KEY is required}"
: "${MONGO_REPLICA_SET:?MONGO_REPLICA_SET is required}"
if [[ "$MONGO_REPLICA_KEY" == replace-* ]]; then
  echo "Set a generated Mongo replica authentication key before startup." >&2
  exit 1
fi
umask 077
printf '%s' "$MONGO_REPLICA_KEY" > /tmp/flowsync-mongo-key
chown mongodb:mongodb /tmp/flowsync-mongo-key
chmod 400 /tmp/flowsync-mongo-key
exec /usr/local/bin/docker-entrypoint.sh mongod --bind_ip_all --replSet "$MONGO_REPLICA_SET" --keyFile /tmp/flowsync-mongo-key

