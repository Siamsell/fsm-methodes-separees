# Projet : transformations d'automates finis

Ce dépôt présente les méthodes FSM→FSM et FSM→UML, leurs variantes et une comparaison ( Modelio).
.
## Choix rapides

| Méthode | Source → cible | Technologie | Résultat |
|---|---|---|---|
| [01 — Java/EMF](01-Java-EMF-FSM-vers-FSM/README.md) | FSM → FSM | Java, EMF, Runnable JAR | FSM filtré et résumé dans la console; visualisation UML dans Modelio avec la méthode 03 |
| [02 — Modelio](02-Modelio-FSM-vers-UML/README.md) | FSM → UML | Macro Jython et API Modelio | Machine à états UML et diagramme dans Modelio |
| [03 — Intégration](03-Integration-JAR-vers-Modelio/README.md) | FSM → FSM → UML | JAR puis macro Modelio | Résultat filtré représenté en UML |
| [04 — Module Java Modelio](04-Module-Java-Modelio-FSM-vers-UML/README.md) | FSM/XMI → UML | Module Java Modelio 5.4 | Commande intégrée, machine et diagramme UML |

## Comparaison

### Java/EMF : transformation FSM vers FSM

Le modèle d'entrée et le modèle de sortie sont conformes au même métamodèle Ecore. Le programme charge l'instance XMI, parcourt le graphe depuis l'état initial et enregistre un nouvel XMI conforme au métamodèle FSM. C'est une transformation de modèles endogène.

Le JAR affiche dans la console le nombre d'états conservés et le chemin du fichier produit. Pour visualiser le résultat dans Modelio sous forme de machine et de diagramme UML, utiliser ensuite la méthode 03, qui intègre le JAR avec Modelio.

### Modelio : transformation FSM vers UML

La macro lit la sérialisation XMI de l'instance FSM, calcule les états accessibles, puis crée des éléments UML natifs dans le projet Modelio et construit un diagramme. La source et la cible relèvent de métamodèles différents : c'est une transformation exogène. Elle convient si le livrable attendu est un modèle et un diagramme UML dans Modelio.

### Module Java Modelio : transformation FSM vers UML

Le module ajoute une commande Java au menu contextuel d'un paquet UML. Elle demande le fichier FSM/XMI, calcule l'accessibilité, puis crée et ouvre une machine à états UML dans le paquet choisi. Cette variante utilise l'API Modelio depuis un module empaqueté en `.jmdac`, sans lancer le JAR EMF externe. Le prototype est fourni, mais son chargement et son exécution dans Modelio doivent encore être validés.

### Différences pratiques

| Critère | Java/EMF | Macro Modelio | Module Java Modelio |
|---|---|---|---|
| Automatisation | JAR lancé avec les chemins d'entrée et de sortie | Macro lancée dans Modelio | Commande de module au clic droit d'un paquet |
| Modèle produit | Instance FSM/XMI filtrée | Machine à états UML dans Modelio | Machine à états UML dans Modelio |
| Dépendances | Java compatible et bibliothèques EMF empaquetées dans le JAR | Modelio 5.x et API de macro/Jython | Modelio 5.4 et API Java du module |
| Choix du fichier | Argument de ligne de commande | Boîte de sélection de fichier | Boîte de sélection de fichier |
| État de vérification | Exécuté avec succès | Création complète exécutée; filtrage à revérifier | Archive produite; chargement et exécution à valider |
| Limite connue | Les gardes ne sont pas évaluées : vrai et faux sont parcourus | Les gardes ne sont pas évaluées | Les gardes ne sont pas évaluées |

## Règle commune d'accessibilité

Le calcul part de l'unique état initial et suit les transitions orientées. Un état accessible doit être atteint par un chemin depuis cet état. Les gardes booléennes ne sont pas évaluées dans les scénarios actuels. Ainsi, une transition inverse depuis un état inaccessible vers un état accessible ne rend pas sa source accessible.

## Organisation

- `01-Java-EMF-FSM-vers-FSM/` : métamodèle, code Java/EMF, JAR et exemples.
- `02-Modelio-FSM-vers-UML/` : macros Modelio autonomes, métamodèle de référence et exemples.
- `03-Integration-JAR-vers-Modelio/` : macro combinée expérimentale et JAR requis.
- `04-Module-Java-Modelio-FSM-vers-UML/` : prototype de module Java Modelio empaqueté en `.jmdac`.

Voir le README de chaque dossier pour les étapes détaillées, l'exécution et les résultats attendus.

## État des vérifications

Le JAR FSM→FSM et la création Modelio de la machine complète/diagramme ont déjà été exécutés avec succès. Les macros filtrées et la macro combinée sont fournies pour les scénarios correspondants. Le prototype de module Java a produit une archive `.jmdac`, mais son chargement et son exécution restent à valider dans Modelio.
