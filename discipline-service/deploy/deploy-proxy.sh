#!/bin/bash

set -euo pipefail

script_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
repo_dir="$(cd -- "$script_dir/../.." && pwd)"
adapter_jar="$repo_dir/eureka-haproxy-adapter/target/adapter.jar"

cd "$script_dir"
source .env

if [[ ! -r "$adapter_jar" ]]; then
    printf 'Adapter JAR not found: %s\nBuild it before deploying.\n' "$adapter_jar" >&2
    exit 1
fi

scp -P "$SSH_PORT" haproxy.cfg start.sh start-instance.sh \
    "$adapter_jar" "$HELIOS_USER@$HELIOS_HOST:~/$REMOTE_DIR/"
