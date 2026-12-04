<p align="center">
  <img src="images/banner.svg" alt="Transformations d'automates finis (FSM)" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Modelio-5.4.01-E30613?style=for-the-badge" alt="Modelio 5.4.01">
  <img src="https://img.shields.io/badge/Plateforme-Windows_10-111111?style=for-the-badge" alt="Windows 10">
  <img src="https://img.shields.io/badge/M%C3%A9thodes-4-E30613?style=for-the-badge" alt="4 méthodes">
  <img src="https://img.shields.io/badge/M%C3%A9tamod%C3%A8le-Ecore-111111?style=for-the-badge" alt="Ecore">
</p>

Ce dépôt compare plusieurs méthodes d'analyse et de transformation d'un automate fini contenant éventuellement des états inaccessibles.

---

## Objectif

> [!NOTE]
> À partir d'une instance FSM conforme au métamodèle Ecore, le projet calcule les états accessibles depuis l'état initial. Selon la méthode, le résultat est un rapport d'analyse, un nouveau fichier FSM filtré ou une machine à états UML créée dans Modelio.

---

## Les quatre méthodes

| | Méthode | Entrée → résultat | Catégorie | Technologie et état |
|:-:|---|---|---|---|
| ![01](https://img.shields.io/badge/01-E30613?style=flat-square) | [Java/EMF](01-Java-EMF-FSM-vers-FSM/README.md) | FSM/XMI → FSM/XMI filtré | Transformation endogène | Java, EMF, JAR — exécutée avec succès |
| ![02](https://img.shields.io/badge/02-E30613?style=flat-square) | [Macros Modelio](02-Modelio-FSM-vers-UML/README.md) | FSM/XMI → machine et diagramme UML | Transformation exogène | Jython et API Modelio — exécutée dans Modelio |
| ![03](https://img.shields.io/badge/03-E30613?style=flat-square) | [JAR puis Modelio](03-Integration-JAR-vers-Modelio/README.md) | FSM/XMI → FSM/XMI → UML | Chaîne endogène puis exogène | JAR Java/EMF et macro Modelio — exécutée sur l'exemple du projet |
| ![04](https://img.shields.io/badge/04-E30613?style=flat-square) | [Module Java Modelio](04-Module-Java-Modelio-FSM-vers-UML/README.md) | FSM/XMI → machine et diagramme UML | Transformation exogène intégrée | Module `.jmdac` — installé et exécuté dans Modelio 5.4 |

### Catégorisation

- **Analyse par macro :** calcule et affiche les états accessibles et inaccessibles ; elle ne produit pas, à elle seule, un nouvel automate.
- **Transformation endogène FSM→FSM :** l'entrée et la sortie sont conformes au même métamodèle Ecore.
- **Transformation exogène FSM→UML :** le modèle FSM source et le modèle UML cible relèvent de métamodèles différents.
- **Chaîne JAR→Modelio :** enchaîne une transformation endogène FSM→FSM et une transformation exogène FSM→UML.

---

## Règle d'accessibilité commune

Le calcul part de l'unique état marqué initial et suit les transitions dans leur sens. Un état est accessible s'il existe un chemin depuis l'état initial jusqu'à lui. Une transition sortant d'un état inaccessible ne rend pas cet état accessible, même si elle pointe vers un état accessible.

> [!CAUTION]
> **Limite commune :** les gardes booléennes ne sont pas évaluées. Le calcul considère toutes les transitions présentes dans le graphe. Les fichiers source doivent respecter la structure FSM/XMI attendue et contenir un état initial.

---

## Environnement et utilisation

- **Modelio :** Open Source 5.4.01, build `202312071609`, Windows 10 x86_64.
- **Macros :** placer les scripts `.py` dans le dossier `macros` du workspace et les référencer dans `.catalog`. Utiliser le même workspace après redémarrage.
- **JAR :** utiliser un Java compatible et passer les chemins d'entrée et de sortie :

```bat
java -jar "chemin\fsm-accessibilite.jar" "chemin\entree.fsm" "chemin\sortie.fsm"
```

- **Module Java Modelio :** ajouter `FSMAccessibilite_0.1.00.jmdac` au catalogue des modules, le déployer dans le projet, puis lancer la commande depuis le menu contextuel du paquet UML cible.
- **Compilation du module :** le projet fournit `build.cmd` ; Maven n'est pas utilisé.

Consulter le README de chaque méthode pour les prérequis, les étapes, les exemples et les résultats attendus.

<details>
<summary><strong>Composants utilisés</strong></summary>

- **Ecore** décrit la structure des automates FSM : automate, états, état initial et transitions.
- **XMI** sérialise une instance concrète conforme à ce métamodèle.
- **Macros Jython et API Modelio** lisent le FSM et créent les éléments UML dans le projet Modelio.
- **Java/EMF** charge et enregistre les instances FSM ; le JAR exécute la transformation FSM→FSM.
- **Module Java `.jmdac`** ajoute une commande de transformation directement au menu contextuel de Modelio.

</details>

---

## Captures

<table>
  <tr>
    <td align="center" width="50%">
      <img src="images/macro-analyse.png" alt="Console Modelio : états accessibles et inaccessibles"><br>
      <sub><b>Analyse des états accessibles et inaccessibles</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="images/module-javar.png" alt="Confirmation de la transformation par le module Java"><br>
      <sub><b>Exécution du module Java Modelio</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="images/fsmj-apres.png" alt="Automate accessible après transformation"><br>
      <sub><b>Résultat de la transformation JAR dans Modelio</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="images/jar-console.png" alt="Console du JAR et nombre d'états conservés"><br>
      <sub><b>Sortie de la transformation Java/EMF</b></sub>
    </td>
  </tr>
</table>

---

## Organisation du dépôt

- `01-Java-EMF-FSM-vers-FSM/` : métamodèle, code Java/EMF, JAR et exemples.
- `02-Modelio-FSM-vers-UML/` : macros Modelio, Ecore de référence et exemples FSM.
- `03-Integration-JAR-vers-Modelio/` : macro qui enchaîne le JAR et la création UML.
- `04-Module-Java-Modelio-FSM-vers-UML/` : code et archive `.jmdac` du module Modelio.
- `rapport/` : source LaTeX, logo Modelio et captures PNG utilisées dans le rapport.
