package jdplus.toolkit.desktop.plugin.workspace.nodes;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.InputVerifier;
import javax.swing.JComponent;
import javax.swing.JTextField;
import jdplus.toolkit.base.api.util.Id;
import jdplus.toolkit.desktop.plugin.workspace.WorkspaceFactory;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;

public class WsName extends NotifyDescriptor.InputLine {

    public WsName(final Id id, String title, String text, final String old) {
        super(title, text);
        setInputText(old);
        textField.addKeyListener(new KeyListener() {
            // To handle VK_ENTER !!!
            @Override
            public void keyTyped(KeyEvent e) {}

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER
                        && !textField.getInputVerifier().verify(textField)) {
                    e.consume();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {}
        });
        textField.setInputVerifier(new InputVerifier() {

            @Override
            public boolean verify(JComponent input) {
                JTextField txt = (JTextField) input;
                String name = txt.getText().trim();
                if (name.equals(old)) return true;
                if (null != WorkspaceFactory.getInstance().getActiveWorkspace().searchDocumentByName(id, name)) {
                    NotifyDescriptor nd =
                            new NotifyDescriptor.Message(name + " is in use. You should choose another name!");
                    DialogDisplayer.getDefault().notify(nd);
                    return false;
                }
                return true;
            }
        });
    }
}
