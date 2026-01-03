#!/bin/bash

# Variables
SRC_PATH="./src"  # Chemin vers les fichiers source
BUILD_PATH="./build"  # Chemin vers le dossier de compilation
LIB_PATH="./lib/*"  # Chemin vers les bibliothèques nécessaires (JADE)

# Création du dossier de build
mkdir -p $BUILD_PATH

# Compilation des fichiers Java
echo "Compilation des fichiers Java..."
javac -cp "$LIB_PATH" -d $BUILD_PATH $SRC_PATH/*.java

# Vérification de la compilation
if [ $? -ne 0 ]; then
    echo "Erreur lors de la compilation."
    exit 1
fi

# Exécution de l'agent Atelier
echo "Exécution de l'agent Atelier..."
java -cp "$BUILD_PATH:$LIB_PATH" jade.Boot -agents "atelier:src.Atelier(lambda1=2,lambda2=5,lambda3=10,n_competence=4,product=(P1 3 1 2),product=(P2 5 1 4),robot=(R1 1 2),robot=(R2 3 4 5))"
