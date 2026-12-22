#!/usr/bin/env bash

start_process() (
    local run_dir="$1" name="$2" match="$3" ready_message="$4"
    shift 4

    local lock_dir="$run_dir/$name.lock"
    umask 077
    mkdir -p "$run_dir"
    if ! mkdir "$lock_dir" 2>/dev/null; then
        printf 'Start is already in progress or a lock was left behind: %s\n' "$lock_dir" >&2
        return 1
    fi
    trap 'rmdir "$lock_dir"' EXIT

    local log="$run_dir/$name.log" pid_file="$run_dir/$name.pid"
    local pid= command_line= deadline

    if [[ -r "$pid_file" ]]; then
        read -r pid < "$pid_file" || true
    fi
    if [[ "$pid" =~ ^[1-9][0-9]*$ ]] && kill -0 "$pid" 2>/dev/null; then
        if ! command_line="$(ps -ww -p "$pid" -o command=)"; then
            printf 'Unable to check PID %s for %s.\n' "$pid" "$name" >&2
            return 1
        fi
    fi
    if [[ " $command_line " == *" $match "* ]]; then
        printf '%s already running (PID %s).\n' "$name" "$pid"
    else
        nohup "$@" > "$log" 2>&1 < /dev/null &
        pid=$!
        printf '%s\n' "$pid" > "$pid_file"
    fi

    if [[ -z "$ready_message" ]]; then
        # HAProxy stays in the foreground with -db. Give it time to open its listeners.
        sleep 1
        if kill -0 "$pid" 2>/dev/null; then
            printf '%s is running (PID %s). Log: %s\n' "$name" "$pid" "$log"
            return 0
        fi
    else
        deadline=$((SECONDS + 90))
        while (( SECONDS < deadline )) && kill -0 "$pid" 2>/dev/null; do
            if grep -Fq "$ready_message" "$log"; then
                printf '%s is ready (PID %s). Log: %s\n' "$name" "$pid" "$log"
                return 0
            fi
            sleep 1
        done
    fi

    printf 'Unable to verify startup of %s. Log: %s\n' "$name" "$log" >&2
    return 1
)

start_instance() (
    if [[ $# != 1 || ! "$1" =~ ^[1-9][0-9]{0,4}$ ]] || (( $1 > 65535 )); then
        printf 'Usage: %s <port 1-65535>\n' "${BASH_SOURCE[0]}" >&2
        return 2
    fi

    local port="$1" host=127.0.0.1
    local root_dir
    root_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
    cd "$root_dir"

    local jar="$root_dir/app.jar" file
    for file in .env "$jar"; do
        if [[ ! -r "$file" ]]; then
            printf 'Required file not found or unreadable: %s\n' "$file" >&2
            return 1
        fi
    done

    source ./.env
    : "${LABWORK_SERVICE_URL:?Set LABWORK_SERVICE_URL in .env}"
    unset _JAVA_OPTIONS

    local java="${JAVA21_HOME:-/usr/local/openjdk21}/bin/java"
    if [[ ! -x "$java" ]]; then
        printf 'Java 21 not found: %s. Set JAVA21_HOME to its installation directory.\n' "$java" >&2
        return 1
    fi

    start_process "$root_dir/.run" "discipline-service-$port" "-jar $jar --server.port=$port" \
        'Started DisciplineServiceApplication in ' \
        "$java" -Xms32m -Xms16m -Xmx128m -XX:MaxMetaspaceSize=128m -XX:+UseSerialGC \
        -jar "$jar" "--server.port=$port" "--server.address=$host" \
        "--eureka.instance.hostname=$host" --eureka.instance.prefer-ip-address=false \
        "--labwork-service.base-url=$LABWORK_SERVICE_URL"
)

if [[ "${BASH_SOURCE[0]}" == "$0" ]]; then
    set -euo pipefail
    start_instance "$@"
fi
