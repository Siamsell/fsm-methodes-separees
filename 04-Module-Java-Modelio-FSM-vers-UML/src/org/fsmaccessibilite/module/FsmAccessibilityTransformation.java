package org.fsmaccessibilite.module;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.modelio.api.modelio.Modelio;
import org.modelio.api.modelio.diagram.IDiagramHandle;
import org.modelio.api.modelio.model.IUmlModel;
import org.modelio.metamodel.diagrams.StateMachineDiagram;
import org.modelio.metamodel.uml.behavior.stateMachineModel.FinalState;
import org.modelio.metamodel.uml.behavior.stateMachineModel.InitialPseudoState;
import org.modelio.metamodel.uml.behavior.stateMachineModel.Region;
import org.modelio.metamodel.uml.behavior.stateMachineModel.State;
import org.modelio.metamodel.uml.behavior.stateMachineModel.StateMachine;
import org.modelio.metamodel.uml.behavior.stateMachineModel.StateVertex;
import org.modelio.metamodel.uml.behavior.stateMachineModel.Transition;
import org.modelio.metamodel.uml.statik.Package;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/** XMI/FSM to UML state machine transformation using Modelio model factories. */
final class FsmAccessibilityTransformation {
    private static final String STATE_REF_MARKER = "//@states.";

    static final class Result {
        final StateMachineDiagram diagram;
        final int reachableStates;
        final int unreachableStates;
        final int transitionCount;

        Result(StateMachineDiagram diagram, int reachableStates, int unreachableStates, int transitionCount) {
            this.diagram = diagram;
            this.reachableStates = reachableStates;
            this.unreachableStates = unreachableStates;
            this.transitionCount = transitionCount;
        }
    }

    private static final class SourceTransition {
        final String name;
        final String guard;
        final int target;

        SourceTransition(String name, String guard, int target) {
            this.name = name;
            this.guard = guard;
            this.target = target;
        }
    }

    private static final class SourceState {
        final String name;
        final boolean initial;
        final boolean terminal;
        final List<SourceTransition> outgoing = new ArrayList<>();

        SourceState(String name, boolean initial, boolean terminal) {
            this.name = name;
            this.initial = initial;
            this.terminal = terminal;
        }
    }

    private FsmAccessibilityTransformation() { }

    static Result transform(File source, Package targetPackage, IUmlModel factory) throws Exception {
        List<SourceState> states = read(source);
        int initialIndex = findInitial(states);
        Set<Integer> reachable = computeReachable(states, initialIndex);

        String machineName = safeName(states, source);
        StateMachine machine = factory.createStateMachine();
        machine.setName(machineName + "_accessible");
        machine.setOwner(targetPackage);

        // Modelio creates the machine's owned top Region automatically. Reuse it;
        // creating a Region separately leaves an orphan and triggers Model Shield E205.
        Region top = machine.getTop();
        if (top == null) {
            throw new IllegalStateException("Modelio n'a pas cree la region principale de la machine.");
        }
        top.setName("Region_principale");
        top.setRepresented(machine);

        InitialPseudoState initialVertex = factory.createInitialPseudoState();
        initialVertex.setName("Initial");
        initialVertex.setParent(top);

        Map<Integer, StateVertex> vertices = new HashMap<>();
        for (int i = 0; i < states.size(); i++) {
            if (!reachable.contains(i)) continue;
            SourceState sourceState = states.get(i);
            StateVertex vertex;
            // UML forbids outgoing transitions from a FinalState. Preserve any FSM
            // transitions by representing such a source as a regular UML State.
            if (sourceState.terminal && sourceState.outgoing.isEmpty()) {
                FinalState finalState = factory.createFinalState();
                finalState.setName(sourceState.name);
                vertex = finalState;
            } else {
                State state = factory.createState();
                state.setName(sourceState.name);
                vertex = state;
            }
            vertex.setParent(top);
            vertices.put(i, vertex);
        }

        List<Transition> diagramTransitions = new ArrayList<>();
        Transition initialTransition = factory.createTransition();
        initialTransition.setName("init_" + states.get(initialIndex).name);
        initialTransition.setSource(initialVertex);
        initialTransition.setTarget(vertices.get(initialIndex));
        diagramTransitions.add(initialTransition);

        for (int i = 0; i < states.size(); i++) {
            if (!reachable.contains(i)) continue;
            for (SourceTransition sourceTransition : states.get(i).outgoing) {
                if (!reachable.contains(sourceTransition.target)) continue;
                Transition transition = factory.createTransition();
                transition.setName(sourceTransition.name);
                transition.setSource(vertices.get(i));
                transition.setTarget(vertices.get(sourceTransition.target));
                if (sourceTransition.guard != null && !sourceTransition.guard.isEmpty()) {
                    transition.setGuard(sourceTransition.guard.toLowerCase());
                }
                diagramTransitions.add(transition);
            }
        }

        StateMachineDiagram diagram = factory.createStateMachineDiagram(
                machineName + "_accessible_diagram", machine, null);
        IDiagramHandle handle = Modelio.getInstance().getDiagramService().getDiagramHandle(diagram);
        try {
            handle.unmask(initialVertex, 40, 180);
            int position = 0;
            for (int i = 0; i < states.size(); i++) {
                if (reachable.contains(i)) {
                    handle.unmask(vertices.get(i), 160 + position * 220, 180);
                    position++;
                }
            }
            for (Transition transition : diagramTransitions) {
                handle.unmask(transition, 0, 0);
            }
            handle.save();
        } finally {
            handle.close();
        }
        return new Result(diagram, reachable.size(), states.size() - reachable.size(), diagramTransitions.size());
    }

    private static List<SourceState> read(File source) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
        dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        dbf.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        dbf.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        Document document = dbf.newDocumentBuilder().parse(source);
        Element root = document.getDocumentElement();

        List<Element> stateNodes = directChildren(root, "states");
        if (stateNodes.isEmpty()) throw new IllegalArgumentException("Le fichier ne contient aucun etat <states>.");
        List<SourceState> states = new ArrayList<>();
        for (int i = 0; i < stateNodes.size(); i++) {
            Element node = stateNodes.get(i);
            String name = node.getAttribute("name");
            if (name.isEmpty()) name = "Etat_" + (i + 1);
            SourceState state = new SourceState(name,
                    Boolean.parseBoolean(node.getAttribute("isInitial")),
                    Boolean.parseBoolean(node.getAttribute("isFinal")));
            for (Element transition : directChildren(node, "outgoingTransitions")) {
                String transitionName = transition.getAttribute("name");
                if (transitionName.isEmpty()) transitionName = "transition_" + (state.outgoing.size() + 1);
                int target = parseTarget(transition.getAttribute("targetState"), stateNodes.size());
                String guard = transition.hasAttribute("garde") ? transition.getAttribute("garde") : null;
                state.outgoing.add(new SourceTransition(transitionName, guard, target));
            }
            states.add(state);
        }
        return states;
    }

    private static List<Element> directChildren(Element parent, String tagName) {
        List<Element> result = new ArrayList<>();
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE && tagName.equals(child.getNodeName())) {
                result.add((Element) child);
            }
        }
        return result;
    }

    private static int parseTarget(String reference, int stateCount) {
        int marker = reference.lastIndexOf(STATE_REF_MARKER);
        if (marker < 0) throw new IllegalArgumentException("Reference targetState non reconnue : " + reference);
        String indexText = reference.substring(marker + STATE_REF_MARKER.length());
        int fragmentEnd = indexText.indexOf('/');
        if (fragmentEnd >= 0) indexText = indexText.substring(0, fragmentEnd);
        int index = Integer.parseInt(indexText);
        if (index < 0 || index >= stateCount) {
            throw new IllegalArgumentException("Reference targetState hors limites : " + reference);
        }
        return index;
    }

    private static int findInitial(List<SourceState> states) {
        int found = -1;
        for (int i = 0; i < states.size(); i++) {
            if (states.get(i).initial) {
                if (found >= 0) throw new IllegalArgumentException("Plusieurs etats initiaux ont ete trouves.");
                found = i;
            }
        }
        if (found < 0) throw new IllegalArgumentException("Aucun etat initial n'a ete trouve.");
        return found;
    }

    private static Set<Integer> computeReachable(List<SourceState> states, int initial) {
        Set<Integer> reachable = new HashSet<>();
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        reachable.add(initial);
        queue.add(initial);
        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            for (SourceTransition transition : states.get(current).outgoing) {
                if (reachable.add(transition.target)) queue.addLast(transition.target);
            }
        }
        return reachable;
    }

    private static String safeName(List<SourceState> states, File source) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
        dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        Element root = dbf.newDocumentBuilder().parse(source).getDocumentElement();
        String name = root.getAttribute("name");
        if (name == null || name.trim().isEmpty()) name = "FSM";
        return name.replaceAll("[^\\p{L}\\p{N}_-]", "_");
    }
}
