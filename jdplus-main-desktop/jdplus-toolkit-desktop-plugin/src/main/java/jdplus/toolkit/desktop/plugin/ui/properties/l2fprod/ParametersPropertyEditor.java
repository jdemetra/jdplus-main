package jdplus.toolkit.desktop.plugin.ui.properties.l2fprod;

import com.l2fprod.common.beans.editor.AbstractPropertyEditor;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import jdplus.toolkit.base.api.data.Parameter;
import jdplus.toolkit.base.api.data.ParameterType;
import jdplus.toolkit.desktop.plugin.util.NbComponents;

/**
 *
 * @author Demortier Jeremy
 */
public class ParametersPropertyEditor extends AbstractPropertyEditor {

    private Parameter[] parameters_;

    public enum Type {
        Undefined,
        Initial,
        Fixed
    }

    private static ParameterType convert(String val) {
        Type t = Type.valueOf(val);
        if (null == t) {
            return ParameterType.Undefined;
        } else {
            return switch (t) {
                case Initial -> ParameterType.Initial;
                case Fixed -> ParameterType.Fixed;
                default -> ParameterType.Undefined;
            };
        }
    }

    private static Type convert(ParameterType t) {
        if (null == t) {
            return Type.Undefined;
        } else {
            return switch (t) {
                case Initial -> Type.Initial;
                case Fixed -> Type.Fixed;
                default -> Type.Undefined;
            };
        }
    }

    public ParametersPropertyEditor() {
        editor = new ParametersEditor();
    }

    void fireChanged(Parameter[] parameters) {
        Parameter[] old = parameters_;
        parameters_ = parameters;
        firePropertyChange(old, parameters);
    }

    void discardChanges() {
        ((ParametersEditor) editor).setParameters(parameters_);
    }

    @Override
    public Object getValue() {
        return parameters_;
    }

    @Override
    public void setValue(Object value) {

        if (null != value && value instanceof Parameter[] parameters) {
            parameters_ = parameters;
            ((ParametersEditor) editor).setParameters(parameters_);
        }
    }

    class ParametersEditor extends JPanel {

        private Parameter[] nparameters_;

        public ParametersEditor() {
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
                        return switch (column) {
                            case 0 -> "Value";
                            case 1 -> "Fixed";
                            default -> "";
                        };
                    }

                    @Override
                    public Class<?> getColumnClass(int columnIndex) {
                        if (columnIndex == 0) {
                            return Double.class;
                        } else {
                            return Type.class;
                        }
                    }

                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return true;
                    }

                    @Override
                    public int getRowCount() {
                        return nparameters_.length;
                    }

                    @Override
                    public Object getValueAt(int row, int column) {
                        Parameter param = nparameters_[row];

                        return switch (column) {
                            case 0 -> param.getValue();
                            case 1 -> convert(param.getType());
                            default -> null;
                        }; // == ParameterType.Fixed;
                    }

                    @Override
                    public void setValueAt(Object aValue, int row, int column) {
                        Parameter param = nparameters_[row];

                        switch (column) {
                            case 0 -> {
                                double val = Double.parseDouble(aValue.toString());
                                nparameters_[row] = Parameter.of(val, param.getType());
                            }
                            case 1 -> nparameters_[row] = Parameter.of(param.getValue(), convert(aValue.toString()));
                        }

                        fireTableCellUpdated(row, column);
                    }
                });

                // table.getColumnModel().getColumn(0).setCellEditor(new CustomNumberEditor());
                JComboBox cb = new JComboBox(Type.values());
                table.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(cb));
                table.setFillsViewportHeight(true);
                pane.add(NbComponents.newJScrollPane(table), BorderLayout.CENTER);
                Window ancestor = SwingUtilities.getWindowAncestor(button);
                final JDialog dlg = new JDialog(ancestor, Dialog.ModalityType.TOOLKIT_MODAL);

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
                    fireChanged(nparameters_);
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
                        fireChanged(nparameters_);
                    }
                });
                dlg.setMinimumSize(new Dimension(300, 300));
                dlg.setLocationRelativeTo(ancestor);
                dlg.setModal(true);
                SwingUtilities.invokeLater(() -> dlg.setVisible(true));
            });

            setLayout(new BorderLayout());
            add(button, BorderLayout.CENTER);
        }

        public void setParameters(final Parameter[] param) {
            nparameters_ = param.clone();
        }

        public Parameter[] getParameters() {
            return nparameters_;
        }
    }
}
