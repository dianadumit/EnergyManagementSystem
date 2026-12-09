#!/bin/sh

echo "[ENTRYPOINT] Starting MonitoringMS (A3 mode)"

# Docker Swarm slot (1,2,3...)
USER_ID=${TASK_SLOT:-1}

export DEVICE_SYNC_QUEUE=sync.user.$USER_ID.device
export INGEST_QUEUE=ingest.user.$USER_ID

echo "[ENTRYPOINT] USER_ID=$USER_ID"
echo "[ENTRYPOINT] DEVICE_SYNC_QUEUE=$DEVICE_SYNC_QUEUE"
echo "[ENTRYPOINT] INGEST_QUEUE=$INGEST_QUEUE"

exec java -jar app.jar
