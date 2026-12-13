# Choix d'un JDK compatible avec le SecurityManager (supprimé à partir de Java 24).
# On peut forcer un JDK précis : JAVA_HOME=/chemin/vers/jdk ./compile.sh
if [ -z "$JAVA_HOME" ]; then
    for d in /usr/lib/jvm/java-21-openjdk-amd64 /usr/lib/jvm/java-17-openjdk-amd64 /usr/lib/jvm/java-11-openjdk-amd64; do
        [ -x "$d/bin/java" ] && JAVA_HOME="$d" && break
    done
fi
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"
JAVAC="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
RACINE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$RACINE"
