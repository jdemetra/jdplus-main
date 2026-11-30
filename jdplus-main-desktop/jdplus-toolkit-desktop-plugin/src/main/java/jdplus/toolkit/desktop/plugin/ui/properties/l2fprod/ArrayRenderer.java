/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package jdplus.toolkit.desktop.plugin.ui.properties.l2fprod;

import static javax.swing.SwingConstants.CENTER;

import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author PALATEJ
 */
public class ArrayRenderer extends DefaultTableCellRenderer {

    public ArrayRenderer() {
        super();
        setBackground(UIManager.getColor("Button.background"));
        setHorizontalAlignment(CENTER);
        setVerticalAlignment(CENTER);
    }

    @Override
    protected void setValue(Object value) {
        // super.setValue(value);
        setText("...");
    }
}
