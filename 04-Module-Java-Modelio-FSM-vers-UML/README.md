# Méthode 4 — Module Java Modelio : FSM vers UML

## Objectif

Ajouter à Modelio 5.4 une commande Java qui demande un fichier FSM/XMI, calcule les états accessibles depuis l'état initial, crée la machine à états UML et ouvre son diagramme.

## Contenu

- `src/` : classe principale du module, commande Modelio et transformation FSM→UML.
- `resources/module.xml` : déclaration du module et de la commande visible depuis le menu contextuel d'un paquet UML.
- `build.cmd` : compilation et empaquetage avec `javac` et `jar`, sans Maven.
- `build/FSMAccessibilite_0.1.00.jmdac` : archive du module à ajouter au catalogue Modelio.

## Compilation

Le script utilise le dossier d'installation Modelio 5.4 et le JDK déclarés en tête de `build.cmd`. Adapter `MODELIO_HOME` et `JDK_BIN` si les chemins du poste diffèrent, puis lancer `build.cmd`. Le `.jmdac` est écrit dans `build/`.

## Installation et lancement

1. Ajouter le `.jmdac` au **catalogue des modules** dans Modelio.
2. Activer **FSM Accessibilite** dans **Configuration > Modules…** du projet.
3. Faire un clic droit sur le paquet UML de destination dans l'explorateur.
4. Choisir **FSM Accessibilite > Transformer un FSM en machine UML accessible**.
5. Sélectionner le fichier `.fsm` ou `.xmi` demandé. Le résultat est créé dans le paquet sélectionné et le diagramme s'ouvre.

## Règle d'accessibilité

Le parcours part de l'unique état `isInitial="true"` et suit toutes les transitions, sans évaluer leur garde. Les états inaccessibles et les transitions incidentes ne sont pas recopiés. Un état final qui possède des transitions sortantes est représenté par un état UML ordinaire, car une transition ne peut pas sortir d'un sommet final UML.

## État

L'archive `.jmdac` a été produite et les fichiers Java ont été générés. La sortie de compilation a aussi signalé une `AccessDeniedException` de `javac` pendant la fermeture de son classpath. Le chargement du module et le lancement de la commande dans Modelio 5.4 restent à valider avant de considérer cette méthode comme vérifiée de bout en bout.
