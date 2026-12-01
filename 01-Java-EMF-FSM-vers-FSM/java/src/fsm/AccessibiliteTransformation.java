package fsm;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

public class AccessibiliteTransformation {

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.out.println(
                "Arguments attendus : <fichier-entree.fsm> <fichier-sortie.fsm>"
            );
            return;
        }

        FsmPackage.eINSTANCE.eClass();

        ResourceSet resourceSet = new ResourceSetImpl();
        resourceSet.getPackageRegistry().put(
            FsmPackage.eNS_URI,
            FsmPackage.eINSTANCE
        );
        resourceSet.getResourceFactoryRegistry()
            .getExtensionToFactoryMap()
            .put("fsm", new XMIResourceFactoryImpl());

        URI inputUri = URI.createFileURI(args[0]);
        URI outputUri = URI.createFileURI(args[1]);

        Resource inputResource = resourceSet.getResource(inputUri, true);

        if (inputResource.getContents().isEmpty()
                || !(inputResource.getContents().get(0) instanceof Automaton)) {
            throw new IllegalArgumentException(
                "Le fichier ne contient pas un Automaton du métamodèle FSM."
            );
        }

        Automaton source = (Automaton) inputResource.getContents().get(0);

        State initial = null;
        for (State state : source.getStates()) {
            if (state.isIsInitial()) {
                if (initial != null) {
                    throw new IllegalStateException(
                        "Plusieurs états initiaux ont été trouvés."
                    );
                }
                initial = state;
            }
        }

        if (initial == null) {
            throw new IllegalStateException(
                "Aucun état initial n'a été trouvé."
            );
        }

        Set<State> accessibles =
            Collections.newSetFromMap(new IdentityHashMap<State, Boolean>());
        Queue<State> aVisiter = new ArrayDeque<>();

        accessibles.add(initial);
        aVisiter.add(initial);

        while (!aVisiter.isEmpty()) {
            State courant = aVisiter.remove();

            for (Transition transition : courant.getOutgoingTransitions()) {
                State cible = transition.getTargetState();

                if (cible != null && accessibles.add(cible)) {
                    aVisiter.add(cible);
                }
            }
        }

        Automaton resultat = FsmFactory.eINSTANCE.createAutomaton();
        resultat.setName(source.getName() + "_accessible");

        Map<State, State> copieEtat = new IdentityHashMap<>();

        for (State ancien : source.getStates()) {
            if (!accessibles.contains(ancien)) {
                continue;
            }

            State copie = FsmFactory.eINSTANCE.createState();
            copie.setName(ancien.getName());
            copie.setIsInitial(ancien.isIsInitial());
            copie.setIsFinal(ancien.isIsFinal());
            copie.setRepresenter(ancien.isRepresenter());

            resultat.getStates().add(copie);
            copieEtat.put(ancien, copie);
        }

        for (State ancienSource : source.getStates()) {
            State nouveauSource = copieEtat.get(ancienSource);

            if (nouveauSource == null) {
                continue;
            }

            for (Transition ancienneTransition
                    : ancienSource.getOutgoingTransitions()) {
                State nouvelleCible =
                    copieEtat.get(ancienneTransition.getTargetState());

                if (nouvelleCible == null) {
                    continue;
                }

                Transition nouvelleTransition =
                    FsmFactory.eINSTANCE.createTransition();

                nouvelleTransition.setName(ancienneTransition.getName());
                nouvelleTransition.setGarde(ancienneTransition.isGarde());
                nouvelleTransition.setTargetState(nouvelleCible);

                nouveauSource.getOutgoingTransitions().add(nouvelleTransition);
            }
        }

        Resource outputResource = resourceSet.createResource(outputUri);
        outputResource.getContents().add(resultat);
        outputResource.save(Collections.emptyMap());

        System.out.println("Transformation terminée.");
        System.out.println("Nombre d'états conservés : " + accessibles.size());
        System.out.println("Fichier résultat : " + outputUri);
    }
}