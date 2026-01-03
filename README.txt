# Gestion d'Atelier de Production

Ce projet est une simulation de gestion d'atelier automatisé utilisant le framework **JADE** (Java Agent DEvelopment Framework). Il permet de coordonner des robots pour la fabrication de produits au sein d'un environnement multi-agents.

## Fonctionnalités
* **Agents Robots** : Gèrent les tâches de fabrication et les ressources.
* **Agent Atelier** : Supervise l'environnement de production et l'ordonnancement.
* **Modélisation de Produits** : Définition des étapes de production nécessaires pour chaque article.

## Structure du Projet
* `src/` : Contient le code source Java (Atelier, Robot, Produit).
* `lib/` : Inclut les dépendances nécessaires, notamment `jade.jar`.
* `run.sh` : Script pour compiler et lancer la plateforme JADE avec les agents.

## Installation et Lancement
1. Assurez-vous que Java est installé sur votre système.
2. Donnez les permissions d'exécution au script : `chmod +x run.sh`.
3. Lancez la simulation : `./run.sh`.

## Auteur
Projet réalisé dans le cadre du module SMA (Systèmes Multi-Agents).
