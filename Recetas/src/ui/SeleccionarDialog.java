package ui;

import control.Recetario;
import logic.Cantidades;
import logic.Ingrediente;
import logic.Utensilio;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SeleccionarDialog<T> extends ContentDialog {
    private JTable table;
    private DefaultTableModel model;
    private final ListaSeleccionablePanel.Type type;
    private final List<T> elements;
    private final List<Object> opciones = new ArrayList<>();
    private JTextField cantidadField;
    private JComboBox<String> etiquetaField;

    public SeleccionarDialog(ListaSeleccionablePanel.Type type, List<T> elements, Window parent) {
        super(parent, "Agregar " + type.toString().toLowerCase(), true);
        this.type = type; this.elements = elements;
        initializeDialog();
        JButton cancelar = new JButton("Cancelar"); cancelar.addActionListener(e -> dispose());
        MainPanel.add(cancelar); pack();
        getRootPane().setDefaultButton(ConfirmarButton);
    }

    private void populateTable() {
        model.setRowCount(0); opciones.clear();
        if (type == ListaSeleccionablePanel.Type.INGREDIENTE) opciones.addAll(Recetario.getInstance().getIngredientes());
        else opciones.addAll(Recetario.getInstance().getUtensilios());
        opciones.sort((a, b) -> a.toString().compareToIgnoreCase(b.toString()));
        for (Object opcion : opciones) model.addRow(new Object[]{opcion});
        ConfirmarButton.setEnabled(false);
    }

    @Override protected void initialize() {
        if (type == ListaSeleccionablePanel.Type.ETIQUETA) {
            Contents.add(new JLabel("Escriba una etiqueta nueva o elija una existente:"));
            etiquetaField = new JComboBox<>(Recetario.getInstance().verEtiquetas().toArray(new String[0]));
            etiquetaField.setEditable(true); etiquetaField.setSelectedItem("");
            Contents.add(etiquetaField);
            return;
        }
        model = new DefaultTableModel(new Object[]{type.toString()}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> ConfirmarButton.setEnabled(table.getSelectedRow() >= 0));
        JScrollPane lista = new JScrollPane(table); lista.setPreferredSize(new Dimension(420, 220));
        Contents.add(lista);
        if (type == ListaSeleccionablePanel.Type.INGREDIENTE) {
            Contents.add(new JLabel("Cantidad (por ejemplo: 1 taza, 2 unidades, al gusto):"));
            cantidadField = new JTextField(24); Contents.add(cantidadField);
        }
        JButton nuevo = new JButton(type == ListaSeleccionablePanel.Type.INGREDIENTE
                ? "Crear ingrediente en alacena" : "Crear utensilio en cocina");
        nuevo.addActionListener(e -> {
            List<Object> anteriores = new ArrayList<>(opciones);
            ContentDialog alta = type == ListaSeleccionablePanel.Type.INGREDIENTE
                    ? new AgregarIngredienteDialog(this) : new AgregarUtensilioDialog(this);
            alta.setVisible(true);
            populateTable();
            for (int i = 0; i < opciones.size(); i++) {
                if (!anteriores.contains(opciones.get(i))) table.setRowSelectionInterval(i, i);
            }
        });
        Contents.add(Box.createVerticalStrut(8)); Contents.add(nuevo);
        populateTable();
    }

    @SuppressWarnings("unchecked") // El Type determina el tipo de lista recibido por cada panel.
    @Override protected void onConfirm() {
        try {
            Object seleccionado;
            if (type == ListaSeleccionablePanel.Type.ETIQUETA) {
                Object texto = etiquetaField.getEditor().getItem();
                String etiqueta = texto == null ? "" : texto.toString().trim();
                if (etiqueta.isEmpty()) throw new IllegalArgumentException("Escriba una etiqueta.");
                for (T elem : elements) if (etiqueta.equalsIgnoreCase(elem.toString()))
                    throw new IllegalArgumentException("La etiqueta ya está asignada a esta receta.");
                seleccionado = etiqueta;
            } else {
                int fila = table.getSelectedRow(); if (fila < 0) return;
                seleccionado = opciones.get(table.convertRowIndexToModel(fila));
                if (type == ListaSeleccionablePanel.Type.INGREDIENTE) {
                    Ingrediente ingrediente = (Ingrediente) seleccionado;
                    for (T elem : elements) if (((Cantidades) elem).getIngrediente().equals(ingrediente))
                        throw new IllegalArgumentException("El ingrediente ya está en la receta; edite su cantidad.");
                    seleccionado = new Cantidades(cantidadField.getText().trim(), ingrediente);
                } else if (elements.contains(seleccionado)) {
                    throw new IllegalArgumentException("El utensilio ya está asignado a esta receta.");
                }
            }
            elements.add((T) seleccionado); dispose();
        } catch (Exception exc) { showErrorMessage("No se pudo agregar", exc); }
    }
}
