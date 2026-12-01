/**
 */
package fsm;

import java.util.Map;

import org.eclipse.emf.common.util.DiagnosticChain;
import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Automaton</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link fsm.Automaton#getStates <em>States</em>}</li>
 *   <li>{@link fsm.Automaton#getTags <em>Tags</em>}</li>
 * </ul>
 *
 * @see fsm.FsmPackage#getAutomaton()
 * @model annotation="http://www.eclipse.org/emf/2002/Ecore constraints='SingleInitialState'"
 * @generated
 */
public interface Automaton extends NamedElement {
	/**
	 * Returns the value of the '<em><b>States</b></em>' containment reference list.
	 * The list contents are of type {@link fsm.State}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>States</em>' containment reference list.
	 * @see fsm.FsmPackage#getAutomaton_States()
	 * @model containment="true" required="true"
	 * @generated
	 */
	EList<State> getStates();

	/**
	 * Returns the value of the '<em><b>Tags</b></em>' containment reference list.
	 * The list contents are of type {@link fsm.Tag}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Tags</em>' containment reference list.
	 * @see fsm.FsmPackage#getAutomaton_Tags()
	 * @model containment="true"
	 * @generated
	 */
	EList<Tag> getTags();

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @model annotation="http://www.eclipse.org/emf/2002/Ecore/OCL/Pivot body='self.states-&gt;select(isInitial)-&gt;size() = 1'"
	 * @generated
	 */
	boolean SingleInitialState(DiagnosticChain diagnostics, Map<Object, Object> context);

} // Automaton
