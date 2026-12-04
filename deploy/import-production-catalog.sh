#!/bin/sh
set -eu

for manifest in \
    cafe-v1 green-space-v1 urban-street-v1 waterfront-v1 \
    expansion-v1 places-expansion-v1 guides-v2 guides-v3 portrait-v4 thin-guides-v5 \
    avatar-guides-v7 avatar-guides-v8 avatar-guide-55-v9 solo-portraits-v1
do
    node dist/catalog/commands/import.js "catalog/$manifest.json"
done
