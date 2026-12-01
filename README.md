# Projet : transformations d'automates finis

Ce dépôt présente séparément les deux méthodes réalisées, puis les compare.

## Choix rapides

| Méthode | Source → cible | Technologie | Résultat |
|---|---|---|---|
| [01 — Java/EMF](01-Java-EMF-FSM-vers-FSM/README.md) | FSM → FSM | Java, EMF, Runnable JAR | Nouvel automate FSM ne contenant que les états accessibles |
| [02 — Modelio](02-Modelio-FSM-vers-UML/README.md) | FSM → UML | Macro Jython et API Modelio | Machine à états UML et diagramme dans Modelio |
| [03 — Intégration](03-Integration-JAR-vers-Modelio/README.md) | FSM → FSM → UML | JAR puis macro Modelio | Résultat filtré représenté en UML |

## Comparaison

### Java/EMF : transformation FSM vers FSM

Le modèle d'entrée et le modèle de sortie sont conformes au même métamodèle Ecore. Le programme charge l'instance XMI, parcourt le graphe depuis l'état initial et enregistre un nouvel XMI conforme au métamodèle FSM. C'est une transformation de modèles endogène. Elle convient si le livrable attendu est un fichier FSM exploitable par les outils EMF.

### Modelio : transformation FSM vers UML

La macro lit la sérialisation XMI de l'instance FSM, calcule les états accessibles, puis crée des éléments UML natifs dans le projet Modelio et construit un diagramme. La source et la cible relèvent de métamodèles différents : c'est une transformation exogène. Elle convient si le livrable attendu est un modèle et un diagramme UML dans Modelio.

### Différences pratiques

| Critère | Java/EMF | Modelio |
|---|---|---|
| Automatisation | JAR lancé avec les chemins d'entrée et de sortie | Macro lancée dans Modelio, choisit le FSM et crée des éléments UML |
| Modèle produit | Instance FSM/XMI filtrée | Machine à états UML dans le projet Modelio |
| Dépendances | Java compatible et bibliothèques EMF empaquetées dans le JAR | Modelio 5.x et API de macro/Jython |
| Réutilisation | Facile à lancer sur différents FSM en changeant les arguments | Réutilisable sur différents fichiers grâce à la boîte de sélection de fichier |
| Limite connue | Les gardes ne sont pas évaluées : vrai et faux sont parcourus | Même règle d'accessibilité; vérifier les macros dans la version Modelio cible |

## Règle commune d'accessibilité

Le calcul part de l'unique état initial et suit les transitions orientées. Un état accessible doit être atteint par un chemin depuis cet état. Les gardes booléennes ne sont pas évaluées dans les scénarios actuels. Ainsi, une transition inverse depuis un état inaccessible vers un état accessible ne rend pas sa source accessible.

## Organisation

- `01-Java-EMF-FSM-vers-FSM/` : métamodèle, code Java/EMF, JAR et exemples.
- `02-Modelio-FSM-vers-UML/` : macros Modelio autonomes, métamodèle de référence et exemples.
- `03-Integration-JAR-vers-Modelio/` : macro combinée expérimentale et JAR requis.

Voir le README de chaque dossier pour les étapes détaillées, l'exécution et les résultats attendus.

## État des vérifications

Le JAR FSM→FSM et la création Modelio de la machine complète/diagramme ont déjà été exécutés avec succès. Les scripts de conversion FSM→UML filtrée et la macro combinée sont fournis pour automatiser les scénarios correspondants; leur exécution finale doit être vérifiée dans l'installation Modelio de présentation.
