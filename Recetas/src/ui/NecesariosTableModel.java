package ui;

import control.Recetario;
import logic.Ingrediente;
import logic.Utensilio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class NecesariosTableModel extends DefaultTableModel {
    private final String type;

    public NecesariosTableModel(String type){
        this.type = type;
        super(new Object[]{type, "Disponible"}, 0);
    }

    @Override
    public Class<?> getColumnClass(int col){
        switch (col){
            case 0:
                return String.class;
            case 1:
                return Boolean.class;
            default:
                return Object.class;
        }
    }

    @Override
    public boolean isCellEditable(int row, int col){
        return col == 1;
    }

    @Override
    public void setValueAt(Object value, int row, int col){
        super.setValueAt(value, row, col);
        if (col != 1) { return; }

        String nombre = (String)getValueAt(row, 0);
        boolean disponible = (boolean)value;

        try{
            switch (type){
                case "Utensilios":
                    Utensilio u = Recetario.getInstance().getUtensilio(nombre);
                    Recetario.getInstance().editarInstrumento(u, u.getNombre(), disponible);
                    break;
                case "Ingredientes":
                    Ingrediente i = Recetario.getInstance().getIngrediente(nombre);
                    Recetario.getInstance().editarIngrediente(i, i.getNombre(), disponible);
                    break;
            }
        }
        catch (Exception exc){
            System.out.println("Error.");
        }
    }
}
