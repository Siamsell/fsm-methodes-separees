# Combined macro: run the FSM-to-FSM JAR, then create and open the resulting UML state machine.
# Select the target UML Package in Modelio before launching this macro.

from java.io import File
from java.lang import ProcessBuilder
from java.util import ArrayList
from org.eclipse.swt import SWT
from org.eclipse.swt.widgets import Display, FileDialog
from javax.xml.parsers import DocumentBuilderFactory
from org.modelio.api.modelio import Modelio
from org.modelio.metamodel.uml.behavior.stateMachineModel import StateMachine as UmlStateMachine
from org.modelio.metamodel.uml.behavior.stateMachineModel import Region as UmlRegion
from org.modelio.metamodel.uml.behavior.stateMachineModel import State as UmlState
from org.modelio.metamodel.uml.behavior.stateMachineModel import FinalState as UmlFinalState
from org.modelio.metamodel.uml.behavior.stateMachineModel import InitialPseudoState as UmlInitialPseudoState
from org.modelio.metamodel.uml.behavior.stateMachineModel import Transition as UmlTransition

dialog = FileDialog(Display.getDefault().getActiveShell(), SWT.OPEN)
dialog.setText("Choisir le FSM source pour la transformation JAR")
dialog.setFilterNames(["Fichiers FSM ou XMI", "Tous les fichiers"])
dialog.setFilterExtensions(["*.fsm;*.xmi", "*.*"])
dialog.setFilterPath(r"C:\Users\hp\Downloads")
source_path = dialog.open()
if source_path is None:
    raise Exception("Selection du fichier FSM annulee.")

# Run the Java/EMF accessibility transformation JAR.
input_file = File(source_path)
input_name = input_file.getName()
if input_name.lower().endswith(".fsm"):
    base_name = input_name[:-4]
else:
    base_name = input_name
output_file = File(input_file.getParentFile(), base_name + "_accessible.fsm")
log_file = File(input_file.getParentFile(), base_name + "_jar.log")

jar_args = ArrayList()
jar_args.add("java")
jar_args.add("-jar")
jar_args.add(r"C:\Users\hp\Downloads\fsm-accessibilite.jar")
jar_args.add(input_file.getAbsolutePath())
jar_args.add(output_file.getAbsolutePath())

builder = ProcessBuilder(jar_args)
builder.redirectErrorStream(True)
builder.redirectOutput(log_file)
process = builder.start()
exit_code = process.waitFor()
if exit_code != 0:
    try:
        log_text = open(log_file.getAbsolutePath(), "r").read()
    except:
        log_text = "Impossible de lire le journal du JAR."
    raise Exception("Le JAR a echoue (code " + str(exit_code) + "): " + log_text)
if not output_file.exists():
    raise Exception("Le JAR n'a pas cree le fichier de sortie FSM.")

print("JAR termine : " + output_file.getAbsolutePath())
source_path = output_file.getAbsolutePath()
# Read the source FSM XMI.
doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(source_path))
root = doc.getDocumentElement()
source_name = root.getAttribute("name")
if not source_name:
    source_name = "FSM"

source_states = []
children = root.getChildNodes()
for i in range(children.getLength()):
    node = children.item(i)
    if node.getNodeType() == node.ELEMENT_NODE and node.getNodeName() == "states":
        source_states.append(node)
if not source_states:
    raise Exception("Aucun etat trouve dans le fichier FSM source.")

# Find the unique initial state.
initial_index = None
for i in range(len(source_states)):
    if source_states[i].getAttribute("isInitial").lower() == "true":
        if initial_index is not None:
            raise Exception("Plusieurs etats initiaux ont ete trouves.")
        initial_index = i
if initial_index is None:
    raise Exception("Aucun etat initial n'a ete trouve.")

# Compute reachability, following all transitions regardless of guard value.
reachable = set([initial_index])
queue = [initial_index]
while queue:
    current = queue.pop(0)
    nested = source_states[current].getChildNodes()
    for j in range(nested.getLength()):
        tr = nested.item(j)
        if tr.getNodeType() != tr.ELEMENT_NODE or tr.getNodeName() != "outgoingTransitions":
            continue
        ref = tr.getAttribute("targetState")
        marker = "//@states."
        pos = ref.rfind(marker)
        if pos < 0:
            continue
        target_index = int(ref[pos + len(marker):])
        if target_index < 0 or target_index >= len(source_states):
            raise Exception("Reference targetState invalide : " + ref)
        if target_index not in reachable:
            reachable.add(target_index)
            queue.append(target_index)

# Modelio macros provide session and elt. The selected element must be a UML Package.
if elt is None or not hasattr(elt, "getOwnedBehavior"):
    raise Exception("Selectionne le paquet UML cible avant de lancer la macro.")

target_package = elt
model = session.getModel()

# Create the target UML state machine. Modelio creates a default top Region,
# but this factory-created Region is orphaned in this runtime. Replace and delete it.
target_machine = model.createStateMachine()
print("DEBUG machine creee : " + str(target_machine))
default_top = target_machine.getTop()
print("DEBUG top par defaut : " + str(default_top))
target_machine.setName(source_name + "_UML_JAR")
target_machine.setOwner(target_package)

top_region = model.createRegion()
top_region.setName("Region_principale")
target_machine.setTop(top_region)
top_region.setRepresented(target_machine)
if default_top is not None and str(default_top) != str(top_region):
    default_top.delete()
print("Machine.top : " + str(target_machine.getTop()))
print("Region.represented : " + str(top_region.getRepresented()))
print("Region.container : " + str(top_region.getCompositionOwner()))

# Create the UML initial pseudostate and reachable state vertices.
initial_vertex = model.createInitialPseudoState()
print("DEBUG pseudo-etat initial cree : " + str(initial_vertex))
initial_vertex.setName("Initial")
initial_vertex.setParent(top_region)

vertices = {}
for i in range(len(source_states)):
    if i not in reachable:
        continue
    src_state = source_states[i]
    state_name = src_state.getAttribute("name")
    has_outgoing = False
    state_children = src_state.getChildNodes()
    for k in range(state_children.getLength()):
        child = state_children.item(k)
        if child.getNodeType() == child.ELEMENT_NODE and child.getNodeName() == "outgoingTransitions":
            has_outgoing = True
            break
    if src_state.getAttribute("isFinal").lower() == "true" and not has_outgoing:
        vertex = model.createFinalState()
        print("DEBUG etat final cree : " + str(vertex))
    else:
        vertex = model.createState()
        print("DEBUG etat cree : " + str(vertex))
        if src_state.getAttribute("isFinal").lower() == "true" and has_outgoing:
            print("Attention : " + state_name + " est final dans FSM mais a des transitions sortantes; cree comme State UML pour conserver les transitions.")
    vertex.setName(state_name)
    vertex.setParent(top_region)
    vertices[i] = vertex

# Add an initial transition from the UML initial pseudostate to the FSM initial state.
first_transition = model.createTransition()
print("DEBUG transition initiale creee : " + str(first_transition))
first_transition.setName("init_" + source_states[initial_index].getAttribute("name"))
first_transition.setSource(initial_vertex)
first_transition.setTarget(vertices[initial_index])
diagram_transitions = [first_transition]

# Create only transitions whose source and target are reachable.
created_transitions = 1
for i in range(len(source_states)):
    if i not in reachable:
        continue
    nested = source_states[i].getChildNodes()
    for j in range(nested.getLength()):
        src_transition = nested.item(j)
        if src_transition.getNodeType() != src_transition.ELEMENT_NODE or src_transition.getNodeName() != "outgoingTransitions":
            continue
        ref = src_transition.getAttribute("targetState")
        marker = "//@states."
        pos = ref.rfind(marker)
        if pos < 0:
            continue
        target_index = int(ref[pos + len(marker):])
        if target_index not in reachable:
            continue
        transition = model.createTransition()
        print("DEBUG transition FSM creee : " + str(transition))
        transition.setName(src_transition.getAttribute("name"))
        transition.setSource(vertices[i])
        transition.setTarget(vertices[target_index])
        guard = src_transition.getAttribute("garde")
        if guard:
            transition.setGuard(guard.lower())
        diagram_transitions.append(transition)
        created_transitions += 1

# Create and populate the graphical state-machine diagram automatically.
diagram = model.createStateMachineDiagram(
    source_name + "_UML_JAR_diagram", target_machine, None
)
diagram_service = Modelio.getInstance().getDiagramService()
diagram_handle = diagram_service.getDiagramHandle(diagram)

# Place the initial pseudostate and states in a readable horizontal row.
diagram_handle.unmask(initial_vertex, 40, 180)
position = 0
for i in range(len(source_states)):
    if i not in reachable:
        continue
    diagram_handle.unmask(vertices[i], 150 + position * 220, 180)
    position += 1

# Display all semantic transitions as diagram links, then save the diagram.
for transition in diagram_transitions:
    diagram_handle.unmask(transition, 0, 0)
diagram_handle.save()
diagram_handle.close()
Modelio.getInstance().getEditionService().openEditor(diagram)

print("Transformation JAR FSM vers FSM puis affichage UML terminee.")
print("Machine creee : " + target_machine.getName())
print("Etats accessibles crees : " + str(len(reachable)))
print("Transitions creees, y compris l'initiale : " + str(created_transitions))
print("Paquet cible : " + target_package.getName())
print("Etats inaccessibles : " + str(len(source_states) - len(reachable)))
print("Diagramme cree et ouvert : " + diagram.getName())
