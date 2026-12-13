#!/bin/bash
# Usage : ./lancer_client.sh [--sans-codebase] [hote] [nom du vétérinaire]
#   --sans-codebase : n'annonce pas de codebase -> le serveur ne peut pas charger
#                     EspeceExotique (ClassNotFoundException, partie 4).
source "$(dirname "$0")/env.sh"
CODEBASE="-Djava.rmi.server.codebase=file://$RACINE/out/client/"
if [ "$1" = "--sans-codebase" ]; then CODEBASE=""; shift; fi
exec "$JAVA" -cp out/client:out/commun \
    -Djava.security.manager=allow \
    -Djava.security.policy=policies/client.policy \
    $CODEBASE \
    tp_RMI.Client "$@"
