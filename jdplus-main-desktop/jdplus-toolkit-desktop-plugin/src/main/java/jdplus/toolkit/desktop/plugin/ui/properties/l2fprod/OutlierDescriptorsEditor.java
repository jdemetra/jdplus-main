/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package jdplus.toolkit.desktop.plugin.ui.properties.l2fprod;

import com.l2fprod.common.beans.editor.AbstractPropertyEditor;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.DateFormatSymbols;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;
import javax.swing.AbstractAction;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import jdplus.toolkit.desktop.plugin.DemetraIcons;
import jdplus.toolkit.desktop.plugin.DemetraUI;
import jdplus.toolkit.desktop.plugin.util.NbComponents;

/**
 *
 * @author Demortier Jeremy
 * @author Mats Maggi
 */
public class OutlierDescriptorsEditor extends AbstractPropertyEditor {

    private Map<LocalDate, List<OutlierDescriptor>> definitions_;
    public boolean isEditMode = true;

    public OutlierDescriptorsEditor() {
        editor = new JButton(new AbstractAction("...") {
            @Override
            public void actionPerformed(ActionEvent e) {
                Window ancestor = SwingUtilities.getWindowAncestor(editor);
                switch (DemetraUI.get().getPrespecifiedOutliersEditor()) {
                    case CALENDAR_GRID:
                        {
                            int first, last, frequency;
                            if (UserInterfaceContext.INSTANCE.getDomain() != null) {
                                first = UserInterfaceContext.INSTANCE
                                        .getDomain()
                                        .getStartPeriod()
                                        .year();
                                last = UserInterfaceContext.INSTANCE
                                        .getDomain()
                                        .getLastPeriod()
                                        .year();
                                frequency = UserInterfaceContext.INSTANCE
                                        .getDomain()
                                        .getAnnualFrequency();
                            } else {
                                first = 1980;
                                last = Year.now(Clock.systemDefaultZone()).getValue();
                                frequency = UserInterfaceContext.INSTANCE.getAnnualFrequency();
                                if (frequency == 0) {
                                    frequency = 12;
                                }
                            }

                            final JPanel pane = new JPanel(new BorderLayout());
                            pane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                            OutliersModel model = new OutliersModel(
                                    first,
                                    last,
                                    frequency,
                                    definitions_ != null ? new HashMap<>(definitions_) : new HashMap<>());
                            final JTable table = new JTable(model);
                            table.getTableHeader().setReorderingAllowed(false);
                            table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
                            table.setColumnSelectionAllowed(true);
                            table.getColumnModel().setColumnSelectionAllowed(true);
                            table.setRowSelectionAllowed(true);
                            table.setCellSelectionEnabled(true);
                            table.setDefaultEditor(OutlierDescriptor.OutlierType[].class, new OutlierTypeEditor());
                            table.setDefaultRenderer(OutlierDescriptor.OutlierType[].class, new OutlierTypeRenderer());
                            DefaultTableCellRenderer intCellRenderer = new DefaultTableCellRenderer();
                            intCellRenderer.setHorizontalAlignment(JLabel.CENTER);
                            table.setDefaultRenderer(Integer.class, intCellRenderer);
                            table.setRowHeight(table.getRowHeight() * 2);

                            final JDialog dialog = new JDialog(ancestor);
                            pane.add(NbComponents.newJScrollPane(table), BorderLayout.CENTER);

                            JPanel subPane = new JPanel();
                            BoxLayout subLayout = new BoxLayout(subPane, BoxLayout.LINE_AXIS);
                            subPane.setLayout(subLayout);
                            subPane.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));

                            JButton clearAllButton = new JButton("Clear all", DemetraIcons.BROOM);
                            clearAllButton.addActionListener(event -> {
                                OutliersModel mdl = (OutliersModel) table.getModel();
                                table.setModel(new OutliersModel(
                                        mdl.getFirstYear(), mdl.getLastYear(), mdl.getFreq(), new HashMap<>()));
                            });
                            clearAllButton.setFocusPainted(false);
                            subPane.add(clearAllButton);

                            String editMode = "Switch to Edit Mode";
                            String selectMode = "Switch to Selection Mode";
                            isEditMode = true;
                            JButton switchSelectionEditMode = new JButton(selectMode);
                            switchSelectionEditMode.setPreferredSize(new Dimension(165, 23));
                            switchSelectionEditMode.addActionListener(event -> {
                                isEditMode = !isEditMode;
                                switchSelectionEditMode.setText(isEditMode ? selectMode : editMode);
                                switchSelectionEditMode.setPreferredSize(new Dimension(165, 23));
                                if (!isEditMode) {
                                    table.setDefaultEditor(OutlierDescriptor.OutlierType[].class, null);
                                    table.setDefaultRenderer(
                                            OutlierDescriptor.OutlierType[].class, new OutlierTypeRenderer(isEditMode));
                                    dialog.setTitle("Pre-specified outliers " + "- Selection Mode");
                                } else {
                                    table.setDefaultEditor(
                                            OutlierDescriptor.OutlierType[].class, new OutlierTypeEditor());
                                    table.setDefaultRenderer(
                                            OutlierDescriptor.OutlierType[].class, new OutlierTypeRenderer(isEditMode));
                                    dialog.setTitle("Pre-specified outliers " + "- Edit Mode");
                                }
                            });
                            switchSelectionEditMode.setFocusPainted(false);
                            subPane.add(switchSelectionEditMode);

                            JButton clearSelectedButton = new JButton("Clear selection", DemetraIcons.EDIT_CLEAR_16);
                            clearSelectedButton.addActionListener(event -> {
                                OutliersModel mdl = (OutliersModel) table.getModel();
                                for (int row : table.getSelectedRows()) {
                                    for (int col : table.getSelectedColumns()) {
                                        mdl.removeValueAt(row, col);
                                    }
                                }
                                table.setModel(new OutliersModel(
                                        mdl.getFirstYear(),
                                        mdl.getLastYear(),
                                        mdl.getFreq(),
                                        mdl.getDefinitions() != null ? mdl.getDefinitions() : new HashMap<>()));
                            });
                            clearSelectedButton.setFocusPainted(false);
                            subPane.add(clearSelectedButton);

                            subPane.add(Box.createHorizontalGlue());

                            if (null == UserInterfaceContext.INSTANCE.getDomain()) {
                                JPanel topPane = new JPanel();
                                BoxLayout topLayout = new BoxLayout(topPane, BoxLayout.LINE_AXIS);
                                topPane.setLayout(topLayout);
                                topPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 3, 0));

                                topPane.add(new JLabel("First year:"));
                                topPane.add(Box.createHorizontalStrut(10));
                                final JSpinner spinnerFirst =
                                        new JSpinner(new SpinnerNumberModel(first, 1950, last, 1));
                                spinnerFirst.setEditor(new JSpinner.NumberEditor(spinnerFirst, "#"));
                                topPane.add(spinnerFirst);
                                topPane.add(Box.createHorizontalStrut(20));
                                topPane.add(new JLabel("Last year:"));
                                topPane.add(Box.createHorizontalStrut(10));
                                final JSpinner spinnerLast = new JSpinner(new SpinnerNumberModel(last, 1950, last, 1));
                                spinnerLast.setEditor(new JSpinner.NumberEditor(spinnerLast, "#"));
                                topPane.add(spinnerLast);
                                //                            topPane.add(Box.createHorizontalStrut(20));
                                //                            topPane.add(new JLabel("Frequency:"));
                                //                            topPane.add(Box.createHorizontalStrut(10));
                                //                            final JComboBox comboFreq = new JComboBox(new Integer[]{1,
                                // 4, 12});
                                //                            comboFreq.setSelectedItem(frequency);
                                //                            topPane.add(comboFreq);
                                final int AnnualFrequency = frequency;
                                spinnerFirst.addChangeListener((ChangeEvent e1) -> {
                                    if ((Integer) spinnerFirst.getValue() > (Integer) spinnerLast.getValue()) {
                                        spinnerLast.setValue(spinnerFirst.getValue());
                                    } else {
                                        table.setModel(new OutliersModel(
                                                (Integer) spinnerFirst.getValue(),
                                                (Integer) spinnerLast.getValue(),
                                                AnnualFrequency,
                                                //                                            (Integer)
                                                // comboFreq.getSelectedItem(),
                                                definitions_ != null ? definitions_ : new HashMap<>()));
                                    }
                                });

                                spinnerLast.addChangeListener((ChangeEvent e1) -> {
                                    if ((Integer) spinnerFirst.getValue() > (Integer) spinnerLast.getValue()) {
                                        spinnerFirst.setValue(spinnerLast.getValue());
                                    } else {
                                        table.setModel(new OutliersModel(
                                                (Integer) spinnerFirst.getValue(),
                                                (Integer) spinnerLast.getValue(),
                                                AnnualFrequency,
                                                //                                            (Integer)
                                                // comboFreq.getSelectedItem(),
                                                definitions_ != null ? definitions_ : new HashMap<>()));
                                    }
                                });

                                //                            comboFreq.addItemListener((ItemEvent e1) -> {
                                //                                if (e1.getStateChange() == ItemEvent.SELECTED) {
                                //                                    table.setModel(new OutliersModel((Integer)
                                // spinnerFirst.getValue(),
                                //                                            (Integer) spinnerLast.getValue(),
                                //                                            (Integer) comboFreq.getSelectedItem(),
                                //                                            definitions_ != null ? definitions_ : new
                                // HashMap<>()));
                                //                                }
                                //                            });
                                pane.add(topPane, BorderLayout.NORTH);
                            }

                            dialog.setContentPane(pane);

                            JButton okButton = new JButton("OK");
                            okButton.addActionListener(event -> {
                                dialog.setVisible(false);
                                closeDialog(table);
                            });
                            okButton.setFocusPainted(false);
                            subPane.add(okButton);

                            final JButton cancelButton = new JButton("Cancel");
                            cancelButton.setPreferredSize(new Dimension(80, 27));
                            cancelButton.setFocusPainted(false);
                            cancelButton.addActionListener(event -> {
                                TableCellEditor cellEditor = table.getCellEditor();
                                if (cellEditor != null) {
                                    cellEditor.stopCellEditing();
                                }
                                dialog.setVisible(false);
                            });
                            subPane.add(cancelButton);
                            pane.add(subPane, BorderLayout.SOUTH);
                            dialog.addWindowListener(new WindowAdapter() {
                                @Override
                                public void windowClosing(WindowEvent e) {
                                    TableCellEditor cellEditor = table.getCellEditor();
                                    if (cellEditor != null) {
                                        cellEditor.stopCellEditing();
                                    }
                                    dialog.setVisible(false);
                                }
                            });

                            dialog.pack();
                            dialog.setModalityType(JDialog.ModalityType.APPLICATION_MODAL);
                            dialog.setTitle("Pre-specified outliers " + "- Edit Mode");
                            dialog.setLocationRelativeTo(ancestor);
                            dialog.setVisible(true);
                        }
                        break;

                    case LIST:
                        {
                            final ArrayEditorDialog<OutlierDescriptor> arrayEditorDialog = new ArrayEditorDialog<>(
                                    ancestor,
                                    null != definitions_ ? getDescriptors() : new OutlierDescriptor[] {},
                                    OutlierDescriptor::new,
                                    OutlierDescriptor::duplicate);
                            arrayEditorDialog.setTitle("Pre-specified outliers");
                            arrayEditorDialog.setLocationRelativeTo(ancestor);
                            arrayEditorDialog.setVisible(true);
                            if (arrayEditorDialog.isDirty()) {
                                setDescriptors(arrayEditorDialog.getElements());
                            }
                        }
                        break;
                }
            }
        });
    }

    private void closeDialog(JTable table) {
        TableCellEditor cellEditor = table.getCellEditor();
        if (cellEditor != null) {
            cellEditor.stopCellEditing();
        }
        Map<LocalDate, List<OutlierDescriptor>> old = definitions_;
        Map<LocalDate, List<OutlierDescriptor>> modelDefs = ((OutliersModel) table.getModel()).getDefinitions();
        OutlierDescriptor[] list =
                modelDefs.values().stream().flatMap(Collection::stream).toArray(OutlierDescriptor[]::new);
        setValue(list);
        OutlierDescriptorsEditor.this.firePropertyChange(old, definitions_);
    }

    private void setDescriptors(List<OutlierDescriptor> elements) {
        Map<LocalDate, List<OutlierDescriptor>> old = definitions_;
        definitions_ = new HashMap<>();
        for (OutlierDescriptor element : elements) {
            LocalDate key = element.getPosition();
            if (!definitions_.containsKey(key) || definitions_.get(key) == null) {
                definitions_.put(key, new ArrayList<>());
            }
            definitions_.get(key).add(element.duplicate());
        }
        firePropertyChange(old, definitions_);
    }

    private OutlierDescriptor[] getDescriptors() {
        return definitions_.values().stream()
                .flatMap(Collection::stream)
                .map(OutlierDescriptor::new)
                .sorted((o1, o2) -> o1.getPosition().compareTo(o2.getPosition()))
                .toArray(OutlierDescriptor[]::new);
    }

    @Override
    public void setValue(Object value) {
        definitions_ = new HashMap<>();
        if (value instanceof OutlierDescriptor[] descriptors) {
            OutlierDescriptor[] outs = descriptors;
            for (OutlierDescriptor out : outs) {
                LocalDate key = out.getPosition();
                if (!definitions_.containsKey(key) || definitions_.get(key) == null) {
                    definitions_.put(key, new ArrayList<>());
                }
                // makes copies
                definitions_.get(key).add(out.duplicate());
            }
        }
    }

    @Override
    public Object getValue() {
        return definitions_.values().stream().flatMap(Collection::stream).toArray(OutlierDescriptor[]::new);
    }

    static class OutliersModel extends DefaultTableModel {

        private final int firstYear_;
        private final int lastYear_;
        private final int freq_;
        private final Map<LocalDate, List<OutlierDescriptor>> defs_;
        private final String[] months;

        public Map<LocalDate, List<OutlierDescriptor>> getDefinitions() {
            return defs_;
        }

        public int getFirstYear() {
            return firstYear_;
        }

        public int getLastYear() {
            return lastYear_;
        }

        public int getFreq() {
            return freq_;
        }

        public OutliersModel(int first, int last, int freq, Map<LocalDate, List<OutlierDescriptor>> defs) {
            this.firstYear_ = first;
            this.lastYear_ = last;
            this.freq_ = freq;
            this.defs_ = defs;
            this.months = new DateFormatSymbols(Locale.getDefault(Locale.Category.FORMAT)).getShortMonths();
        }

        @Override
        public int getColumnCount() {
            return freq_ + 1;
        }

        @Override
        public String getColumnName(int column) {
            if (column == 0) {
                return "Year";
            }
            switch (freq_) {
                case 12 -> {
                    return months[column - 1];
                }
                case 4 -> {
                    return "Q" + column;
                }
                default -> {
                    return "Period-" + Integer.toString(column);
                }
            }
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0) {
                return Integer.class;
            } else {
                return OutlierDescriptor.OutlierType[].class;
            }
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return column != 0;
        }

        @Override
        public int getRowCount() {
            return 1 + lastYear_ - firstYear_;
        }

        @Override
        public Object getValueAt(int row, int column) {
            if (column == 0) {
                return firstYear_ + row;
            }
            final LocalDate day = LocalDate.of(firstYear_ + row, (column - 1) * (12 / freq_) + 1, 1);
            if (defs_.containsKey(day)) {
                return defs_.get(day).stream().map(OutlierDescriptor::getType).toArray();
            } else {
                return null;
            }
        }

        @Override
        public void setValueAt(Object aValue, int row, int column) {
            final LocalDate day = LocalDate.of(firstYear_ + row, (column - 1) * (12 / freq_) + 1, 1);
            if (aValue != null) {
                defs_.put(day, new ArrayList<>());

                Object[] values = (Object[]) aValue;
                for (Object o : values) {
                    OutlierDescriptor toAdd = new OutlierDescriptor(day, (OutlierDescriptor.OutlierType) o);
                    if (!defs_.get(day).contains(toAdd)) {
                        defs_.get(day).add(toAdd);
                    }
                }
            }
        }

        public void removeValueAt(int row, int column) {
            if (isCellEditable(row, column)) {
                final LocalDate day = LocalDate.of(firstYear_ + row, (column - 1) * (12 / freq_) + 1, 1);
                defs_.remove(day);
            }
        }
    }

    static class OutlierTypeRenderer extends DefaultTableCellRenderer {

        private final JPanel panel_;
        private final boolean isEditMode;

        public OutlierTypeRenderer() {
            this(true);
        }

        public OutlierTypeRenderer(boolean isEditMode) {
            this.isEditMode = isEditMode;
            panel_ = new JPanel();
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            panel_.setToolTipText(null);
            panel_.removeAll();
            setHorizontalAlignment(JLabel.CENTER);
            if (null != value) {
                Object[] input = (Object[]) value;
                if (input.length != 0) {
                    OutlierDescriptor.OutlierType[] oType =
                            Arrays.copyOf(input, input.length, OutlierDescriptor.OutlierType[].class);
                    panel_.setLayout(new GridLayout(oType.length > 2 ? 2 : 1, 2));
                    panel_.setToolTipText(
                            Arrays.stream(oType).map(Enum::toString).collect(Collectors.joining(", ")));

                    for (OutlierDescriptor.OutlierType t : oType) {
                        JLabel label = new JLabel(t.toString()) {
                            @Override
                            protected void paintComponent(Graphics g) {
                                Graphics2D g2 = (Graphics2D) g.create();

                                if (isSelected && !isEditMode) {
                                    g2.setColor(table.getSelectionBackground());
                                    g2.fillRect(0, 0, getWidth(), getHeight());
                                    // criss-cross lines
                                    Color col = OutlierColorChooser.getColor(t.toString());
                                    g2.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), 200));
                                    g2.setStroke(new BasicStroke(2.0f));

                                    int distance = 7;

                                    for (int x = -getHeight(); x < getWidth(); x += distance) {
                                        g2.drawLine(x, getHeight(), x + getHeight(), 0);
                                    }
                                } else {
                                    g2.setColor(OutlierColorChooser.getColor(t.toString()));
                                    g2.fillRect(0, 0, getWidth(), getHeight());
                                }
                                g2.dispose();
                                super.paintComponent(g);
                            }
                        };
                        label.setHorizontalAlignment(JLabel.CENTER);
                        label.setOpaque(false);
                        label.setFont(label.getFont().deriveFont(10.0f));
                        if (isSelected && !isEditMode) {
                            label.setForeground(table.getSelectionForeground());
                        } else {
                            label.setForeground(OutlierColorChooser.getForeColor(t.toString()));
                        }
                        panel_.add(label);
                    }
                    panel_.setOpaque(true);
                    return panel_;
                }
            }
            panel_.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return panel_;
        }
    }

    static class OutlierTypeEditor extends AbstractCellEditor implements TableCellEditor {

        private final OutlierCheckComboBox box;

        public OutlierTypeEditor() {
            OutlierDescriptor.OutlierType[] items = {
                null,
                OutlierDescriptor.OutlierType.AO,
                OutlierDescriptor.OutlierType.LS,
                OutlierDescriptor.OutlierType.TC,
                OutlierDescriptor.OutlierType.SO
            };
            box = new OutlierCheckComboBox(items);
        }

        @Override
        public Object getCellEditorValue() {
            return box.getSelectedItems();
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table, Object value, boolean isSelected, int row, int column) {
            box.uncheckAllItems();
            if (value != null) {
                box.addSelectedItems(Arrays.stream((Object[]) value)
                        .map(o -> (OutlierDescriptor.OutlierType) o)
                        .toArray(OutlierDescriptor.OutlierType[]::new));
            }

            return box;
        }
    }

    class CheckListRenderer extends JCheckBox implements ListCellRenderer {

        @Override
        public Component getListCellRendererComponent(
                JList list, Object value, int index, boolean isSelected, boolean hasFocus) {
            OutlierCheckComboBox.CheckListItem item = (OutlierCheckComboBox.CheckListItem) value;
            setEnabled(list.isEnabled());
            setSelected(item.isSelected());
            setFont(list.getFont());
            setBackground(OutlierColorChooser.getColor(item.getType().toString()));
            setForeground(OutlierColorChooser.getForeColor(item.getType().toString()));
            setText(value.toString());
            return this;
        }
    }

    public enum PrespecificiedOutliersEditor {
        CALENDAR_GRID("Calendar-like Grid"),
        LIST("List of outliers");

        private final String description;

        PrespecificiedOutliersEditor(String d) {
            description = d;
        }

        @Override
        public String toString() {
            return description;
        }
    }
}
