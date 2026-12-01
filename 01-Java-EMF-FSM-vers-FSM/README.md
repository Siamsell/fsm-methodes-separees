# Méthode 1 — Java/EMF : FSM vers FSM

## But

À partir d'une instance XMI conforme à `FiniteStateMachine.ecore`, produire un second fichier FSM qui conserve l'état initial, tous les états accessibles depuis celui-ci, ainsi que les transitions dont les deux extrémités sont conservées.

## Contenu

- `metamodel/FiniteStateMachine.ecore` : métamodèle Ecore source et cible.
- `java/src/fsm/` : code EMF généré et `AccessibiliteTransformation.java`.
- `java/lib/fsm-accessibilite.jar` : exécutable Runnable JAR.
- `examples/` : quatre instances FSM de test.

## Principe de la règle

1. Charger le modèle FSM avec EMF.
2. Trouver l'unique état `isInitial=true`.
3. Faire un parcours en largeur des transitions sortantes.
4. Garder les états visités.
5. Copier les transitions reliant deux états conservés.
6. Enregistrer un nouvel XMI FSM.

La garde n'est pas évaluée : les transitions vraies et fausses sont toutes suivies. Le résultat est une transformation M2M endogène, car source et cible utilisent le même Ecore.

## Exécution

Depuis la racine du dépôt :

```bat
java -jar 01-Java-EMF-FSM-vers-FSM\java\lib\fsm-accessibilite.jar 01-Java-EMF-FSM-vers-FSM\examples\fsm_3_etats_inaccessibles.fsm resultat.fsm
```

Arguments : `fichier-entree.fsm fichier-sortie.fsm`. Il faut un Java compatible avec le JAR (Java 11 ou plus récent dans l'environnement de travail Modelio utilisé).

## Régénérer dans Eclipse

1. Importer l'Ecore dans un projet EMF.
2. Générer ou importer les classes Java EMF.
3. Ajouter `AccessibiliteTransformation.java` au package `fsm`.
4. Régler la conformité de compilation sur Java 11 ou plus récent.
5. Exporter comme **Runnable JAR**, en incluant les bibliothèques nécessaires.

## Exemples et résultats attendus

- `instance_fsm_correct.fsm` : 4 états accessibles (S1–S4), S5 et S6 inaccessibles.
- `fsm_3_etats_inaccessibles.fsm` : 3 accessibles (S1–S3), 3 inaccessibles (S4–S6).
- `fsm_cas_transition_inverse.fsm` : S4 pointe vers S3 mais reste inaccessible; résultat S1–S3.
- `fsm_scenario3_cycles_jar.fsm` : le cycle S1–S2 est accessible et le cycle S4–S5 ne l'est pas; résultat attendu S1–S3.

## Limites

Un état n'est pas accessible simplement parce qu'il a une transition vers un état accessible : le chemin doit partir de l'état initial dans le sens des flèches. Les gardes ne sont pas interprétées. Vérifier que l'instance respecte les contraintes du métamodèle, notamment l'état initial unique.
