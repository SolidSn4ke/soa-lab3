#!/usr/bin/env bash
set -euo pipefail

start_haproxy=true
if [[ "${1:-}" == --skip-haproxy && $# == 1 ]]; then
    start_haproxy=false
elif (( $# != 0 )); then
    printf 'Usage: %s [--skip-haproxy]\n' "$0" >&2
    exit 2
fi

root_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$root_dir"

source "$root_dir/start-instance.sh"

run_dir="$root_dir/.run"
proxy_config="$root_dir/haproxy.cfg"
adapter_jar="$root_dir/adapter.jar"

if [[ "$start_haproxy" == true ]]; then
    for file in .env "$proxy_config"; do
        if [[ ! -r "$file" ]]; then
            printf 'Required file not found or unreadable: %s\n' "$file" >&2
            exit 1
        fi
    done

    source ./.env
    : "${HAPROXY_BIN:?Set HAPROXY_BIN in .env}"
    if ! command -v "$HAPROXY_BIN" >/dev/null; then
        printf 'HAProxy not found: %s\n' "$HAPROXY_BIN" >&2
        exit 1
    fi
fi

if [[ ! -r "$adapter_jar" ]]; then
    printf 'Required file not found or unreadable: %s\n' "$adapter_jar" >&2
    exit 1
fi

java="${JAVA21_HOME:-/usr/local/openjdk21}/bin/java"
if [[ ! -x "$java" ]]; then
    printf 'Java 21 not found: %s. Set JAVA21_HOME to its installation directory.\n' "$java" >&2
    exit 1
fi

unset _JAVA_OPTIONS
umask 077
mkdir -p "$run_dir"
lock_dir="$run_dir/start.lock"
if ! mkdir "$lock_dir" 2>/dev/null; then
    printf 'Start is already in progress or a lock was left behind: %s\n' "$lock_dir" >&2
    exit 1
fi
trap 'rmdir "$lock_dir"' EXIT

if [[ "$start_haproxy" == true ]]; then
    "$HAPROXY_BIN" -c -f "$proxy_config"
fi

for port in 42702 42703; do
    start_instance "$port"
done

if [[ "$start_haproxy" == true ]]; then
    start_process "$run_dir" haproxy "-db -f $proxy_config" '' "$HAPROXY_BIN" -db -f "$proxy_config"
fi

start_process "$run_dir" eureka-haproxy-adapter "-jar $adapter_jar" \
    'Started AdapterApplication in ' \
    "$java" -Xms32m -Xmx256m -XX:MaxMetaspaceSize=192m -XX:+UseSerialGC \
    -jar "$adapter_jar"
