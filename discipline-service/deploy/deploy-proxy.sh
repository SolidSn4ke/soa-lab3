#!/bin/bash

source .env

scp -P $SSH_PORT haproxy.cfg start.sh start-instance.sh \
    $HELIOS_USER@$HELIOS_HOST:~/$REMOTE_DIR/
