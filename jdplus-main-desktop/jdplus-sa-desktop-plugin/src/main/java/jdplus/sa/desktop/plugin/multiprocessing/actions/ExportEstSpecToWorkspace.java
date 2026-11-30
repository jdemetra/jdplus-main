package jdplus.sa.desktop.plugin.multiprocessing.actions;

import static jdplus.toolkit.desktop.plugin.workspace.nodes.RenameAction.NAME_MESSAGE;
import static jdplus.toolkit.desktop.plugin.workspace.nodes.RenameAction.RENAME_TITLE;

import jdplus.sa.base.api.SaItem;
import jdplus.sa.base.api.SaSpecification;
import jdplus.sa.desktop.plugin.multiprocessing.ui.MultiProcessingController;
import jdplus.sa.desktop.plugin.multiprocessing.ui.MultiProcessingDocument;
import jdplus.sa.desktop.plugin.multiprocessing.ui.MultiProcessingManager;
import jdplus.sa.desktop.plugin.multiprocessing.ui.SaBatchUI;
import jdplus.sa.desktop.plugin.multiprocessing.ui.SaNode;
import jdplus.toolkit.desktop.plugin.ui.ActiveViewAction;
import jdplus.toolkit.desktop.plugin.workspace.WorkspaceFactory;
import jdplus.toolkit.desktop.plugin.workspace.WorkspaceItem;
import jdplus.toolkit.desktop.plugin.workspace.nodes.WsName;
import nbbrd.design.ClassNameConstant;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;
import org.openide.awt.ActionID;
import org.openide.awt.ActionReference;
import org.openide.awt.ActionReferences;
import org.openide.awt.ActionRegistration;
import org.openide.util.NbBundle.Messages;

@ActionID(category = "SaProcessing", id = ExportEstSpecToWorkspace.ID)
@ActionRegistration(displayName = "#CTL_ExportEstSpecToWorkspace", lazy = false)
@ActionReferences({
    @ActionReference(path = MultiProcessingManager.CONTEXTPATH + EstSpecification.PATH, position = 1516),
    @ActionReference(path = MultiProcessingManager.LOCALPATH + EstSpecification.PATH, position = 1516)
})
@Messages("CTL_ExportEstSpecToWorkspace=Copy to workspace")
public final class ExportEstSpecToWorkspace extends ActiveViewAction<SaBatchUI> {

    @ClassNameConstant
    public static final String ID = "jdplus.sa.desktop.plugin.multiprocessing.actions.ExportEstSpecToWorkspace";

    public ExportEstSpecToWorkspace() {
        super(SaBatchUI.class);
        refreshAction();
        putValue(NAME, Bundle.CTL_ExportEstSpecToWorkspace());
    }

    @Override
    protected void refreshAction() {
        SaBatchUI ui = context();
        enabled = ui != null && ui.getSelectionCount() == 1 && getEstSpec(ui.getSelection()[0]) != null;
    }

    private SaSpecification getEstSpec(SaNode saNode) {
        SaSpecification spec = null;
        if (saNode.getOutput() != null) {
            spec = saNode.getOutput().getDefinition().getEstimationSpec();
        }
        return spec;
    }

    @Override
    protected void process(SaBatchUI cur) {
        SaNode[] selection = cur.getSelection();
        if (selection == null || selection.length != 1) {
            return;
        }
        SaNode o = selection[0];
        SaItem item = o.getOutput();
        SaSpecification spec = getEstSpec(o);
        MultiProcessingController controller = cur.getController();
        WorkspaceItem<MultiProcessingDocument> document = controller.getDocument();
        WorkspaceFactory.getInstance().getManagers().stream()
                .filter(mgr -> mgr.getItemClass().equals(spec.getClass()))
                .findFirst()
                .ifPresentOrElse(
                        wsMgr -> {
                            String newName = wsMgr.getNextItemName(null);
                            WsName nd = new WsName(wsMgr.getId(), NAME_MESSAGE, RENAME_TITLE, newName);
                            if (DialogDisplayer.getDefault().notify(nd) == NotifyDescriptor.OK_OPTION) {
                                if (!nd.getInputText().isBlank()) {
                                    newName = nd.getInputText().trim();
                                }
                                WorkspaceItem<SaSpecification> ndoc =
                                        WorkspaceItem.newItem(wsMgr.getId(), newName, spec);
                                ndoc.setComments(item.getComment());
                                WorkspaceFactory.getInstance()
                                        .getActiveWorkspace()
                                        .add(ndoc);
                                // The following code ensures the copied spec is displayed as the node's estimation spec
                                SaNode n = o.withEstimationSpecification(ndoc.getElement());
                                document.getElement().replace(o.getId(), n);
                                cur.redrawAll();
                                document.setDirty();
                                controller.setSaProcessingState(MultiProcessingController.SaProcessingState.READY);
                            }
                        },
                        () -> {
                            NotifyDescriptor nd = new NotifyDescriptor.Message(
                                    "Could not copy specification to workspace (No manager found)");
                            DialogDisplayer.getDefault().notify(nd);
                        });
    }
}
