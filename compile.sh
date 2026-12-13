#!/bin/bash
# Compile les trois parties dans des répertoires SÉPARÉS :
#   out/commun  : interfaces distantes + classes sérialisables partagées
#   out/serveur : implémentations côté serveur (ne voit PAS les classes du client)
#   out/client  : programme client + EspeceExotique (codebase du client)
set -e
source "$(dirname "$0")/env.sh"
rm -rf out && mkdir -p out/commun out/serveur out/client
"$JAVAC" -encoding UTF-8 -d out/commun  $(find src/commun  -name '*.java')
"$JAVAC" -encoding UTF-8 -d out/serveur -cp out/commun $(find src/serveur -name '*.java')
"$JAVAC" -encoding UTF-8 -d out/client  -cp out/commun $(find src/client  -name '*.java')
echo "Compilation OK avec $("$JAVAC" -version 2>&1)"
