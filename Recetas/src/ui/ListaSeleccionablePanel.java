package ui;

import logic.Cantidades;
import logic.Utensilio;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Trabaja sobre listas del borrador, nunca sobre las listas de la receta original.
 * INGREDIENTE usa Cantidades, UTENSILIO usa Utensilio y ETIQUETA usa String.
 */
public class ListaSeleccionablePanel<T> extends JPanel {
    public enum Type {
        UTENSILIO, INGREDIENTE, ETIQUETA;
        @Override public String toString() {
            return switch (this) { case UTENSILIO -> "Utensilio"; case INGREDIENTE -> "Ingrediente"; case ETIQUETA -> "Etiqueta"; };
        }
    }
    private final Type type;
    private final List<T> elements;
    private final boolean readonly;
    private final JTable table;
    private final DefaultTableModel model;

    public ListaSeleccionablePanel(Type type, List<T> elements, boolean readonly) {
        super(new BorderLayout(6, 6));
        this.type = type; this.elements = elements; this.readonly = readonly;
        Object[] columnas = type == Type.INGREDIENTE
                ? new Object[]{"Ingrediente", "Cantidad (texto)"} : new Object[]{type.toString()};
        model = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) {
                return !ListaSeleccionablePanel.this.readonly && type == Type.INGREDIENTE && col == 1;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        if (!readonly) {
            JButton agregar = new JButton("Agregar " + type.toString().toLowerCase());
            JButton quitar = new JButton("Quitar seleccionado"); quitar.setEnabled(false);
            table.getSelectionModel().addListSelectionListener(e -> quitar.setEnabled(table.getSelectedRow() >= 0));
            agregar.addActionListener(e -> {
                if (!finalizarEdicion()) return;
                new SeleccionarDialog<T>(type, elements, SwingUtilities.getWindowAncestor(this)).setVisible(true);
                refreshTable();
            });
            quitar.addActionListener(e -> {
                int fila = table.getSelectedRow();
                if (fila < 0 || !finalizarEdicion()) return;
                elements.remove(table.convertRowIndexToModel(fila));
                refreshTable();
            });
            JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
            botones.add(agregar); botones.add(quitar); add(botones, BorderLayout.SOUTH);
        }
        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (T elemento : elements) {
            switch (type) {
                case INGREDIENTE -> {
                    Cantidades c = (Cantidades) elemento;
                    model.addRow(new Object[]{c.getIngrediente().getNombre(), c.getCantidad()});
                }
                case UTENSILIO -> model.addRow(new Object[]{((Utensilio) elemento).getNombre()});
                case ETIQUETA -> model.addRow(new Object[]{elemento});
            }
        }
    }

    /** Guarda incluso la cantidad cuya celda sigue en edición al pulsar Confirmar. */
    public boolean finalizarEdicion() {
        if (readonly) return true;
        if (table.isEditing() && !table.getCellEditor().stopCellEditing()) return false;
        if (type != Type.INGREDIENTE) return true;
        for (int fila = 0; fila < model.getRowCount(); fila++) {
            Object valor = model.getValueAt(fila, 1);
            if (valor == null || valor.toString().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cada ingrediente necesita una cantidad textual.",
                        "Cantidad requerida", JOptionPane.ERROR_MESSAGE);
                table.changeSelection(fila, 1, false, false); table.editCellAt(fila, 1);
                return false;
            }
        }
        for (int fila = 0; fila < model.getRowCount(); fila++) {
            ((Cantidades) elements.get(fila)).setCantidad(model.getValueAt(fila, 1).toString().trim());
        }
        return true;
    }
}
