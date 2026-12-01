# Intégration — JAR FSM→FSM puis affichage UML dans Modelio

Cette macro expérimentale enchaîne deux étapes : elle lance le JAR Java/EMF pour calculer le FSM accessible, puis importe le résultat dans Modelio et crée le diagramme UML.

## Fichiers

- `fsm-accessibilite.jar` : JAR de la méthode 1.
- `05_JAR_Transformer_et_Afficher_UML.py` : macro Modelio combinée.

## Configuration

La macro contient actuellement le chemin Windows `C:\Users\hp\Downloads\fsm-accessibilite.jar`. Si le JAR se trouve ailleurs, modifier la valeur dans `jar_args.add(...)` avant d'enregistrer la macro. Le JAR doit pouvoir s'exécuter avec le Java accessible au processus Modelio.

Dans Modelio, installer la macro via **Configuration > Macros catalog**, sélectionner un paquet UML cible, puis lancer la macro et choisir le FSM source.

## À savoir

Cette intégration ne remplace pas les deux méthodes : elle les enchaîne. Le programme crée d'abord un XMI FSM filtré, puis Modelio le transforme en UML. La macro combinée est expérimentale et doit être vérifiée de bout en bout dans l'installation cible avant la présentation.
