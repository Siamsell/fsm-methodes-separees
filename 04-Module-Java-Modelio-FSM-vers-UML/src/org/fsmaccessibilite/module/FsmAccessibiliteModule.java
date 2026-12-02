package org.fsmaccessibilite.module;

import org.modelio.api.module.AbstractJavaModule;
import org.modelio.api.module.IPeerModule;
import org.modelio.api.module.context.IModuleContext;
import org.modelio.api.module.context.configuration.IModuleAPIConfiguration;
import org.modelio.api.module.lifecycle.DefaultModuleLifeCycleHandler;
import org.modelio.api.module.lifecycle.IModuleLifeCycleHandler;

/** Main entry point loaded by Modelio for the FSM accessibility module. */
public final class FsmAccessibiliteModule extends AbstractJavaModule {
    private final IModuleLifeCycleHandler lifecycle;
    private final IPeerModule peer;

    public FsmAccessibiliteModule(IModuleContext context) {
        super(context);
        this.lifecycle = new DefaultModuleLifeCycleHandler(this);
        this.peer = new IPeerModule() {
            @Override public String getName() { return FsmAccessibiliteModule.this.getName(); }
            @Override public String getDescription() { return FsmAccessibiliteModule.this.getDescription(); }
            @Override public org.modelio.vbasic.version.Version getVersion() { return FsmAccessibiliteModule.this.getVersion(); }
            @Override public IModuleAPIConfiguration getConfiguration() { return FsmAccessibiliteModule.this.getModuleContext().getPeerConfiguration(); }
        };
    }

    @Override public IModuleLifeCycleHandler getLifeCycleHandler() { return lifecycle; }
    @Override public IPeerModule getPeerModule() { return peer; }
    @Override public String getModuleImagePath() { return null; }
    @Override public String getLabel() { return "FSM Accessibilite"; }
    @Override public String getDescription() { return "Transforme un fichier FSM en machine a etats UML limitee aux etats accessibles."; }
}
