#!/bin/sh

export JAVA_VERSION=21
export _JAVA_OPTIONS="-XX:MaxHeapSize=512m -XX:MaxMetaspaceSize=128m"

cd "$(dirname "$0")"

# Загружаем настройки
. ./.env

# Первый экземпляр
echo "Starting discipline-service on port 42702..."
nohup java -jar app.jar \
    --server.port=42702 \
    --server.address=127.0.0.1 \
    --labwork-service.base-url="$LABWORK_SERVICE_URL" \
    > discipline1.log 2>&1 &

# Второй экземпляр
echo "Starting discipline-service on port 42703..."
nohup java -jar app.jar \
    --server.port=42703 \
    --server.address=127.0.0.1 \
    --labwork-service.base-url="$LABWORK_SERVICE_URL" \
    > discipline2.log 2>&1 &

# HAProxy
echo "Starting HAProxy..."
nohup "$HAPROXY_BIN" -f haproxy.cfg \
    > haproxy.log 2>&1 &

echo "All services started!"