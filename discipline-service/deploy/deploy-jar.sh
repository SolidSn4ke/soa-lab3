#!/bin/bash

source .env

cd ..

mvn clean package

scp -P $SSH_PORT target/*.jar \
    $HELIOS_USER@$HELIOS_HOST:~/$REMOTE_DIR/app.jar