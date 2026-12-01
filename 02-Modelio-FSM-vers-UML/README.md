# Méthode 2 — Modelio : FSM vers UML

## But

Lire une instance FSM XMI et créer dans Modelio une machine à états UML, puis son diagramme. La macro de conversion accessible ne crée que les états atteignables depuis l'état initial.

## Contenu

- `metamodel/FiniteStateMachine.ecore` : Ecore de référence de la source.
- `modelio/macros/03_Importer_FSM_Complet_Vers_UML.py` : conversion complète FSM→UML.
- `modelio/macros/04_Transformer_FSM_Accessible_Vers_UML.py` : conversion des seuls états accessibles.
- `examples/` : instances FSM de démonstration.

## Nature de la transformation

La macro lit le XMI comme XML, applique la règle d'accessibilité en Jython, puis crée une cible UML avec l'API Modelio. La source est conforme à l'Ecore FSM et la cible au métamodèle UML : transformation exogène. Le XMI est le format d'échange, pas le langage de règles.

## Installer et lancer

1. Ouvrir le projet Modelio et repérer/créer le paquet UML de destination.
2. Dans **Configuration > Macros catalog**, ajouter le fichier `.py` à partir de son chemin.
3. Rendre la macro visible dans le menu contextuel/toolbar si souhaité.
4. Sélectionner le paquet UML de destination dans l'arbre du modèle.
5. Lancer la macro; choisir le `.fsm` lorsque la boîte de dialogue apparaît.
6. La macro crée la machine et son diagramme dans Modelio.

La macro complète conserve tous les états. La macro accessible filtre d'abord par parcours orienté, puis crée les éléments UML et le diagramme. Il n'est pas nécessaire de dessiner le diagramme à la main.

## Exemples et résultats attendus

Les fichiers dans `examples/` sont partagés avec la méthode Java/EMF :

- `instance_fsm_correct.fsm` → 4 états accessibles.
- `fsm_3_etats_inaccessibles.fsm` → 3 états accessibles.
- `fsm_cas_transition_inverse.fsm` → S4 demeure inaccessible malgré l'arête S4→S3.
- `fsm_scenario3_cycles_jar.fsm` → le cycle inaccessible n'est pas inclus.

## Correspondance des états finaux

Un `FinalState` UML ne peut pas être la source d'une transition. Si un état FSM marqué final possède des transitions sortantes, la macro le mappe en `State` UML ordinaire pour préserver ces arêtes et éviter la règle Modelio R2830. Sans sortie, il devient un `FinalState`.

## Limites et vérification

Les gardes booléennes ne sont pas évaluées; les deux valeurs de garde comptent comme des transitions possibles. La création complète de machine/diagramme a été exécutée dans Modelio 5.4. Vérifier la macro de filtrage dans la version utilisée pour la présentation.
