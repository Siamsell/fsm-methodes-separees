/**
 */
package fsm;

import org.eclipse.emf.ecore.EObject;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Tag</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link fsm.Tag#isDistinguished <em>Distinguished</em>}</li>
 *   <li>{@link fsm.Tag#getFirstState <em>First State</em>}</li>
 *   <li>{@link fsm.Tag#getSecondState <em>Second State</em>}</li>
 * </ul>
 *
 * @see fsm.FsmPackage#getTag()
 * @model
 * @generated
 */
public interface Tag extends EObject {
	/**
	 * Returns the value of the '<em><b>Distinguished</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Distinguished</em>' attribute.
	 * @see #setDistinguished(boolean)
	 * @see fsm.FsmPackage#getTag_Distinguished()
	 * @model
	 * @generated
	 */
	boolean isDistinguished();

	/**
	 * Sets the value of the '{@link fsm.Tag#isDistinguished <em>Distinguished</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Distinguished</em>' attribute.
	 * @see #isDistinguished()
	 * @generated
	 */
	void setDistinguished(boolean value);

	/**
	 * Returns the value of the '<em><b>First State</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>First State</em>' reference.
	 * @see #setFirstState(State)
	 * @see fsm.FsmPackage#getTag_FirstState()
	 * @model
	 * @generated
	 */
	State getFirstState();

	/**
	 * Sets the value of the '{@link fsm.Tag#getFirstState <em>First State</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>First State</em>' reference.
	 * @see #getFirstState()
	 * @generated
	 */
	void setFirstState(State value);

	/**
	 * Returns the value of the '<em><b>Second State</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Second State</em>' reference.
	 * @see #setSecondState(State)
	 * @see fsm.FsmPackage#getTag_SecondState()
	 * @model
	 * @generated
	 */
	State getSecondState();

	/**
	 * Sets the value of the '{@link fsm.Tag#getSecondState <em>Second State</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Second State</em>' reference.
	 * @see #getSecondState()
	 * @generated
	 */
	void setSecondState(State value);

} // Tag
