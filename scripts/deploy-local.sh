#!/usr/bin/env bash

SCRIPT_DIR=$(realpath $(dirname ${BASH_SOURCE[0]}))
PROJECT_BASE_DIR=$(realpath $SCRIPT_DIR/..)

APP_NAME=struts-mailreader
CONTAINER_NAME=springing-$APP_NAME
DOCKER=$((which podman &> /dev/null) && echo podman || echo docker)

main() {
  build \
  && deploy_local
}

build() {
  (cd $PROJECT_BASE_DIR
    ./gradlew clean build
  )
}

deploy_local() {
  (cd $PROJECT_BASE_DIR
    $DOCKER build -t $CONTAINER_NAME . \
    && $DOCKER rm -f $CONTAINER_NAME \
    && $DOCKER run -d \
         -p 8080:8080 \
         --name $CONTAINER_NAME \
         $CONTAINER_NAME
  )
}

main
