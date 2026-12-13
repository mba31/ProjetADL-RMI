#!/bin/bash
# Usage : ./lancer_serveur.sh [seuils]      ex. ./lancer_serveur.sh 2,4,10
source "$(dirname "$0")/env.sh"
SEUILS="${1:-100,500,1000}"
exec "$JAVA" -cp out/serveur:out/commun \
    -Djava.security.manager=allow \
    -Djava.security.policy=policies/serveur.policy \
    -Djava.rmi.server.useCodebaseOnly=false \
    -Dcabinet.seuils="$SEUILS" \
    tp_RMI.Serveur
