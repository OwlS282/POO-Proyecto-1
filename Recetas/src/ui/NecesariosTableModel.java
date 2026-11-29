package ui;

import javax.swing.table.DefaultTableModel;

public class NecesariosTableModel extends DefaultTableModel {
    public NecesariosTableModel(String type){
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
}
