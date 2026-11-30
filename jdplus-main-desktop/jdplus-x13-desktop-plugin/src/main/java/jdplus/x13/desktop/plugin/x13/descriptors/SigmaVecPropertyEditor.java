/*
 * Copyright 2023 National Bank of Belgium
 *
 * Licensed under the EUPL, Version 1.2 or – as soon they will be approved
 * by the European Commission - subsequent versions of the EUPL (the "Licence");
 * You may not use this work except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 *
 * https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the Licence for the specific language governing permissions and
 * limitations under the Licence.
 */
package jdplus.x13.desktop.plugin.x13.descriptors;

import com.l2fprod.common.beans.editor.AbstractPropertyEditor;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import jdplus.toolkit.base.api.timeseries.calendars.CalendarUtility;
import jdplus.toolkit.desktop.plugin.util.NbComponents;
import jdplus.x13.base.api.x11.SigmaVecOption;

/**
 *
 * @author Christiane Hofer
 */
public class SigmaVecPropertyEditor extends AbstractPropertyEditor {

    private SigmaVecOption[] groups;

    public SigmaVecPropertyEditor() {
        editor = new SigmavecEditor();
    }

    void fireChanged(SigmaVecOption[] groups) {
        SigmaVecOption[] old = this.groups;
        this.groups = groups;
        firePropertyChange(old, this.groups);
    }

    @Override
    public Object getValue() {
        return groups;
    }

    @Override
    public void setValue(Object value) {
        if (null != value && value instanceof SigmaVecOption[] options) {
            groups = options;
            ((SigmavecEditor) editor).setGroups(groups);
        }
    }

    public void discardChanges() {
        ((SigmavecEditor) editor).setGroups(groups);
    }

    class SigmavecEditor extends JPanel {

        private SigmaVecOption[] ngroups;

        public SigmavecEditor() {
            final JButton button = new JButton("...");
            button.addActionListener(event -> {
                JPanel pane = new JPanel(new BorderLayout());
                final JTable table = new JTable(new DefaultTableModel() {

                    @Override
                    public int getColumnCount() {
                        return 2;
                    }

                    @Override
                    public String getColumnName(int column) {
                        if (column == 0) {
                            return "Period";
                        } else {
                            return "Group";
                        }
                    }

                    @Override
                    public Class<?> getColumnClass(int columnIndex) {
                        if (columnIndex == 0) {
                            return String.class;
                        } else {
                            return SigmaVecOption.class;
                        }
                    }

                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return column == 1;
                    }

                    @Override
                    public int getRowCount() {
                        return ngroups.length;
                    }

                    @Override
                    public Object getValueAt(int row, int column) {
                        if (column == 0) {
                            return CalendarUtility.formatPeriod(ngroups.length, row);
                        } else {
                            return ngroups[row];
                        }
                    }

                    @Override
                    public void setValueAt(Object aValue, int row, int column) {
                        if (column == 1) {
                            ngroups[row] = (SigmaVecOption) aValue;
                        }
                        fireTableCellUpdated(row, column);
                    }
                });

                table.setDefaultEditor(SigmaVecOption.class, new CustomSigmavecEditor());
                table.setFillsViewportHeight(true);
                pane.add(NbComponents.newJScrollPane(table), BorderLayout.CENTER);

                Window ancestor = SwingUtilities.getWindowAncestor(button);
                JDialog dlg = new JDialog(ancestor, Dialog.ModalityType.TOOLKIT_MODAL);

                final JPanel buttonPane = new JPanel();
                BoxLayout layout = new BoxLayout(buttonPane, BoxLayout.LINE_AXIS);
                buttonPane.setLayout(layout);
                buttonPane.add(Box.createGlue());
                final JButton okButton = new JButton("OK");
                okButton.setPreferredSize(new Dimension(80, 27));
                okButton.addActionListener(okEvent -> {
                    if (table.getCellEditor() != null) {
                        table.getCellEditor().stopCellEditing();
                    }
                    fireChanged(ngroups);
                    dlg.setVisible(false);
                });
                okButton.setFocusPainted(false);
                buttonPane.add(okButton);
                final JButton cancelButton = new JButton("Cancel");
                cancelButton.setPreferredSize(new Dimension(80, 27));
                cancelButton.setFocusPainted(false);
                cancelButton.addActionListener(cancelEvent -> {
                    if (table.getCellEditor() != null) {
                        table.getCellEditor().stopCellEditing();
                    }
                    discardChanges();
                    dlg.setVisible(false);
                });
                buttonPane.add(cancelButton);
                buttonPane.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
                pane.add(buttonPane, BorderLayout.SOUTH);
                pane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                dlg.setContentPane(pane);
                dlg.addWindowListener(new WindowAdapter() {

                    @Override
                    public void windowClosing(WindowEvent e) {
                        if (table.getCellEditor() != null) {
                            table.getCellEditor().stopCellEditing();
                        }
                        discardChanges();
                        dlg.setVisible(false);
                    }
                });
                dlg.setMinimumSize(new Dimension(300, 350));
                dlg.setModal(true);
                dlg.setLocationRelativeTo(ancestor);
                dlg.setVisible(true);
                if (table.getCellEditor() != null) {
                    table.getCellEditor().stopCellEditing();
                }
            });

            setLayout(new BorderLayout());
            add(button, BorderLayout.CENTER);
        }

        public void setGroups(final SigmaVecOption[] param) {
            ngroups = param.clone();
        }
    }
}

class CustomSigmavecEditor extends AbstractCellEditor implements TableCellEditor {

    private final JComboBox cb;

    public CustomSigmavecEditor() {
        DefaultComboBoxModel model = new DefaultComboBoxModel(SigmaVecOption.values());
        cb = new JComboBox(model);
    }

    @Override
    public Object getCellEditorValue() {
        return cb.getSelectedItem();
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        cb.setSelectedItem(value);
        return cb;
    }
}
