package ui;

import logic.Ingrediente;
import logic.Utensilio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ListaSeleccionablePanel<T> extends JPanel {
    private final int imgDimensions = 50;
    enum Type{
        UTENSILIO,
        INGREDIENTE,
        ETIQUETA;

        @Override
        public String toString(){
            switch (this){
                case UTENSILIO:
                    return "Utensilio";
                case INGREDIENTE:
                    return "Ingrediente";
                case ETIQUETA:
                    return "Etiqueta";
                default:
                    return "???";
            }
        }
    }

    private Type type;
    private JTable table;
    private DefaultTableModel model;

    private JButton addButton;
    private JButton removeButton;

    private boolean readonly;
    private List<T> elements;

    public ListaSeleccionablePanel(ListaSeleccionablePanel.Type type, List<T> elements, boolean readonly){
        this.setLayout(new BorderLayout());
        this.type = type;
        this.elements = elements;

        this.init(readonly);
    }

    private void init(boolean readonly){
        this.table = this.getTable();
        this.add(new JScrollPane(this.table), BorderLayout.CENTER);
        if (!readonly){
            this.addButton = this.MakeButtonWithIcon("add-button.png");
            this.removeButton = this.MakeButtonWithIcon("trash-icon.png");
            this.removeButton.setEnabled(false);
            this.ConnectButtons();

            this.table.getSelectionModel().addListSelectionListener(e ->{
                if (!e.getValueIsAdjusting()){
                    this.removeButton.setEnabled(this.table.getSelectedRow() != -1);
                }
            });

            JPanel panel = new JPanel();
            panel.add(this.addButton);
            panel.add(this.removeButton);

            panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
            this.add(panel, BorderLayout.SOUTH);
        }
        this.refreshTable();
    }

    private void refreshTable() {
        this.model.setRowCount(0);

        for (T elem : this.elements) {
            switch (this.type) {
                case UTENSILIO:
                    this.model.addRow(new Object[]{((Utensilio)elem).getNombre()});
                    break;
                case INGREDIENTE:
                    this.model.addRow(new Object[]{((Ingrediente)elem).getNombre()});
                    break;
                case ETIQUETA:
                    this.model.addRow(new Object[]{elem});
                    break;
            }
        }
    }

    protected String getSelectedNombre(){
        int selectedRow = this.table.getSelectedRow();
        if (selectedRow == -1) { return null; }

        String nombre = String.valueOf(this.model.getValueAt(selectedRow, 0));
        return nombre;
    }

    protected JButton MakeButtonWithIcon(String imgPath){
        JButton button = new JButton();
        ImageIcon icon = new ImageIcon(getClass().getResource("/" + imgPath));
        Image scaled = icon.getImage().getScaledInstance(this.imgDimensions, this.imgDimensions, Image.SCALE_SMOOTH);
        button.setIcon(new ImageIcon(scaled));

        return button;
    }

    private void ConnectButtons(){
        this.addButton.addActionListener(e -> {
            try{
                ContentDialog dialog = new SeleccionarDialog<T>(this.type, this.elements, this.getWindow());
                dialog.setVisible(true);
                this.refreshTable();
            }
            catch (Exception exc){
                this.showBasicError(exc);
            }
        });

        switch (this.type){
            case UTENSILIO:
                this.removeButton.addActionListener(e ->{
                    try{
                        String nombre = this.getSelectedNombre();
                        elements.removeIf(elem -> ((Utensilio)elem).getNombre().equals(nombre));
                        this.refreshTable();
                    }
                    catch (Exception exc){
                        showBasicError(exc);
                    }
                });
                break;
            case INGREDIENTE:
                this.removeButton.addActionListener(e ->{
                    try{
                        String nombre = this.getSelectedNombre();
                        elements.removeIf(elem -> ((Ingrediente)elem).getNombre().equals(nombre));
                        this.refreshTable();
                    }
                    catch (Exception exc){
                        showBasicError(exc);
                    }
                });
                break;
            case ETIQUETA:
                this.removeButton.addActionListener(e ->{
                    try{
                        String nombre = this.getSelectedNombre();
                        elements.removeIf(elem -> elem.equals(nombre));
                        this.refreshTable();
                    }
                    catch (Exception exc){
                        showBasicError(exc);
                    }
                });
                break;
        }
    }

    private JTable getTable(){
        switch (this.type){
            case UTENSILIO:
                this.model = new DefaultTableModel(new Object[] {"Utensilio"}, 0);
                break;
            case INGREDIENTE:
                this.model = new DefaultTableModel(new Object[] {"Ingrediente"}, 0);
                break;
            case ETIQUETA:
                this.model = new DefaultTableModel(new Object[] {"Etiqueta"}, 0);
                break;
        }
        JTable res = new JTable(this.model);
        res.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return res;
    }

    protected void showBasicError(Exception exc){
        JOptionPane.showMessageDialog(this, exc.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private Window getWindow(){
        return SwingUtilities.getWindowAncestor(this);
    }
}
