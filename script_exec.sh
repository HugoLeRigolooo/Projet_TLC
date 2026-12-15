#!/bin/sh
set -eu

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
ANTLR_JAR="$SCRIPT_DIR/Frontend/antlr-3.5.3-complete.jar"
COMPILER_JAR=${whilecompilatorpath:-"$SCRIPT_DIR/build/compilator/CompilatorWhile.jar"}
ExportPath=${ExportPath:-"$SCRIPT_DIR/java"}

mkdir -p "$ExportPath/bin"
ExportPath=$(CDPATH= cd -- "$ExportPath" && pwd)

help() {
    echo "help : $0 [-e] fichier1.while [fichier2.while ...]"
    echo "  -e  compile puis exécute chaque programme"
}

if [ "$#" -gt 0 ] && [ "$1" = "-h" ]; then
    help
    exit 0
fi

Execute=0
if [ "$#" -gt 0 ] && [ "$1" = "-e" ]; then
    Execute=1
    shift
fi

if [ "$#" -eq 0 ]; then
    help >&2
    exit 2
fi

if [ ! -f "$COMPILER_JAR" ]; then
    echo "JAR du compilateur introuvable: $COMPILER_JAR" >&2
    exit 1
fi
if [ ! -f "$ANTLR_JAR" ]; then
    echo "JAR ANTLR introuvable: $ANTLR_JAR" >&2
    exit 1
fi

for Fichier in "$@"; do
    if [ ! -f "$Fichier" ]; then
        echo "Fichier introuvable: $Fichier" >&2
        exit 1
    fi

    NomBase=$(printf '%s\n' "$Fichier" | sed 's|.*/||; s/\.while$//')

    echo "Génération Java pour $Fichier ..."
    java -cp "$COMPILER_JAR:$ANTLR_JAR" Main "$Fichier"

    FichierJavaSource="${Fichier%.while}.java"
    FichierJava="$ExportPath/$NomBase.java"
    SourceJavaAbsolue=$(CDPATH= cd -- "$(dirname -- "$FichierJavaSource")" && pwd)/$(basename -- "$FichierJavaSource")
    mv -f -- "$FichierJavaSource" "$FichierJava"
    if [ ! -f "$FichierJava" ]; then
        echo "Fichier Java généré introuvable : $FichierJava" >&2
        exit 1
    fi

    NomClasse=$(sed -n '1s/^class \([^[:space:]]*\) {.*/\1/p' "$FichierJava")
    if [ -z "$NomClasse" ]; then
        echo "Nom de classe introuvable dans $FichierJava" >&2
        exit 1
    fi

    echo "Compilation de $FichierJava ..."
    javac -cp "$COMPILER_JAR" -d "$ExportPath/bin" "$FichierJava"

    if [ "$Execute" -eq 1 ]; then
        echo "Exécution de $NomClasse ..."
        java -cp "$ExportPath/bin:$COMPILER_JAR" "$NomClasse"
    fi
done