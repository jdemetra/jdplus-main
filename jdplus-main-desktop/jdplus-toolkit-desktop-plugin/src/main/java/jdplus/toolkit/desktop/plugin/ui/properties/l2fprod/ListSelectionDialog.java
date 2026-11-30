/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package jdplus.toolkit.desktop.plugin.ui.properties.l2fprod;

import ec.util.list.swing.JListSelection;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

/**
 *
 * @author Jean Palate
 * @param <T>
 */
public class ListSelectionDialog<T> extends JDialog {

    private final JListSelection<T> list;
    private List<T> oldSel;

    public ListSelectionDialog(final Window owner) {
        super(owner);

        final JPanel pane = new JPanel(new BorderLayout());
        pane.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));

        list = new JListSelection<>();
        list.setPreferredSize(new Dimension(150, 200));
        list.setSearchVisible(true);
        pane.add(list, BorderLayout.NORTH);

        final JPanel buttonPane = new JPanel();
        BoxLayout layout = new BoxLayout(buttonPane, BoxLayout.LINE_AXIS);
        buttonPane.setLayout(layout);
        buttonPane.add(Box.createGlue());
        final JButton okButton = new JButton("OK");
        okButton.setPreferredSize(new Dimension(80, 27));
        okButton.setFocusPainted(false);
        okButton.addActionListener(event -> setVisible(false));
        buttonPane.add(okButton);
        final JButton cancelButton = new JButton("Cancel");
        cancelButton.setPreferredSize(new Dimension(80, 27));
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(event -> {
            list.getTargetModel().clear();
            oldSel.forEach(list.getTargetModel()::addElement);
            ListSelectionDialog.this.setVisible(false);
        });
        buttonPane.add(cancelButton);
        buttonPane.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
        pane.add(buttonPane, BorderLayout.SOUTH);
        pane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        setMinimumSize(new Dimension(400, 200));
        setContentPane(pane);
        pack();
        setModal(true);

        setLocationRelativeTo(null);
        ListSelectionDialog.this.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        ListSelectionDialog.this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                list.getTargetModel().clear();
                oldSel.forEach(list.getTargetModel()::addElement);
                ListSelectionDialog.this.setVisible(false);
            }
        });
    }

    public List<T> getSelection() {
        return list.getSelectedValues();
    }

    public void set(List<T> input) {
        list.getSourceModel().clear();
        list.getTargetModel().clear();
        input.forEach(list.getSourceModel()::addElement);
    }

    public void set(List<T> input, List<T> sel) {
        oldSel = sel;
        set(input);
        sel.forEach(list.getTargetModel()::addElement);
    }
}
