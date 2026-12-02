package org.fsmaccessibilite.module;

import java.io.File;
import java.util.List;
import java.util.Map;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;
import org.modelio.api.modelio.Modelio;
import org.modelio.api.modelio.model.IModelingSession;
import org.modelio.api.modelio.model.ITransaction;
import org.modelio.api.modelio.model.IUmlModel;
import org.modelio.api.module.IModule;
import org.modelio.api.module.command.DefaultModuleCommandHandler;
import org.modelio.api.modelio.model.scope.ElementScope;
import org.modelio.metamodel.uml.statik.Package;
import org.modelio.vcore.smkernel.mapi.MObject;

/** Context command available on a UML package. */
public final class TransformFsmCommand extends DefaultModuleCommandHandler {
    @Override
    public void initialize(List<ElementScope> scopes, Map<String, String> parameters) {
        super.initialize(scopes, parameters);
    }

    @Override
    public boolean accept(List<MObject> selected, IModule module) {
        return selected != null && selected.size() == 1 && selected.get(0) instanceof Package;
    }

    @Override
    public void actionPerformed(List<MObject> selected, IModule module) {
        if (!accept(selected, module)) return;
        Package targetPackage = (Package) selected.get(0);
        Shell shell = Display.getDefault().getActiveShell();
        FileDialog chooser = new FileDialog(shell, SWT.OPEN);
        chooser.setText("Choisir le fichier FSM/XMI");
        chooser.setFilterExtensions(new String[] { "*.fsm", "*.xmi", "*.*" });
        chooser.setFilterNames(new String[] { "Fichiers FSM", "Fichiers XMI", "Tous les fichiers" });
        String filePath = chooser.open();
        if (filePath == null) return;

        IModelingSession session = module.getModuleContext().getModelingSession();
        ITransaction tx = session.createTransaction("Transformation FSM vers UML (accessibilite)");
        try {
            IUmlModel factory = session.getModel();
            FsmAccessibilityTransformation.Result result = FsmAccessibilityTransformation.transform(
                    new File(filePath), targetPackage, factory);
            tx.commit();
            Modelio.getInstance().getEditionService().openEditor(result.diagram);
            show(shell, SWT.ICON_INFORMATION, "Transformation terminee",
                    "Machine UML creee et diagramme ouvert.\nEtats accessibles : " + result.reachableStates
                    + "\nEtats inaccessibles ignores : " + result.unreachableStates
                    + "\nTransitions creees (transition initiale incluse) : " + result.transitionCount);
        } catch (Exception ex) {
            tx.rollback();
            ex.printStackTrace();
            show(shell, SWT.ICON_ERROR, "Echec de la transformation", ex.getMessage() == null ? ex.toString() : ex.getMessage());
        } finally {
            tx.close();
        }
    }

    private static void show(Shell shell, int icon, String title, String message) {
        MessageBox box = new MessageBox(shell, SWT.OK | icon);
        box.setText(title);
        box.setMessage(message);
        box.open();
    }
}
