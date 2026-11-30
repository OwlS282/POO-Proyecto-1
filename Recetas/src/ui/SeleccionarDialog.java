package ui;

import control.Recetario;
import logic.Utensilio;
import logic.Ingrediente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SeleccionarDialog<T> extends ContentDialog {
    private JTable table;
    private DefaultTableModel model;
    private ListaSeleccionablePanel.Type type;
    private List<T> elements;

    public SeleccionarDialog(ListaSeleccionablePanel.Type type, List<T> elements, Window parent){
        super(parent, "Seleccionar", true);
        this.type = type;
        this.elements = elements;
    }

    private T getSelectedElem() throws Exception {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {return null;}
        String name = String.valueOf(this.model.getValueAt(selectedRow, 0));

        switch (this.type){
            case UTENSILIO:
                return (T)Recetario.getInstance().getUtensilio(name);
            case INGREDIENTE:
                return (T)Recetario.getInstance().getIngrediente(name);
            case ETIQUETA:
                return (T)name;
            default:
                throw new Exception("Unknown element.");
        }
    }

    private void populateTable(){
        this.model.setRowCount(0);

        switch (this.type){
            case UTENSILIO:
                for (Utensilio u : Recetario.getInstance().getUtensilios()){
                    this.model.addRow(new Object[] {u.getNombre()});
                }
                break;
            case INGREDIENTE:
                for (Ingrediente u : Recetario.getInstance().getIngredientes()){
                    this.model.addRow(new Object[] {u.getNombre()});
                }
                break;
            case ETIQUETA:
                for (String u : Recetario.getInstance().verEtiquetas()){
                    this.model.addRow(new Object[] {u});
                }
                break;
        }
    }

    @Override
    protected void initialize(){
        this.ConfirmarButton.setEnabled(false);

        this.model = new DefaultTableModel(new Object[] {type.toString()}, 0);
        this.table = new JTable(this.model);
        this.table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.table.getSelectionModel().addListSelectionListener(e ->{
            if (e.getValueIsAdjusting()) { return; }
            boolean selected = this.table.getSelectedRow() != -1;
            this.ConfirmarButton.setEnabled(selected);
        });
        JScrollPane pane = new JScrollPane(this.table);
        Contents.add(pane, BorderLayout.NORTH);
        this.populateTable();
    }

    @Override
    protected void onConfirm(){
        try{
            T elem = this.getSelectedElem();
            if (elem == null){
                return;
            }
            if (this.elements.contains(elem))
            {
                throw new Exception("Elemento ya contenido en la receta");
            }
            this.elements.add(elem);
            this.dispose();
        }
        catch (Exception exc){
            showErrorMessage("Error: ", exc);
        }
    }
}
