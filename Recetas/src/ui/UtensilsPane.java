package ui;

import control.Recetario;
import logic.Ingrediente;
import logic.Utensilio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class UtensilsPane extends BasePanel {
    private JButton addUtensilButton;
    private JButton removeUtensilButton;
    private JButton editUtensilButton;

    private JScrollPane utensilsScrollPane;
    private JTable utensilsTable;
    private DefaultTableModel utensilsTableModel;

    public UtensilsPane(LayoutManager rootLayout){
        super(rootLayout);
    }

    @Override
    protected void init(){
        JPanel sideBarPanel = new JPanel();

        sideBarPanel.setLayout(new BoxLayout(sideBarPanel, BoxLayout.Y_AXIS));
        sideBarPanel.add(this.MakeGoHomeButton());

        this.addUtensilButton = this.MakeButtonWithIcon("add-button.png");
        sideBarPanel.add(this.addUtensilButton);

        this.removeUtensilButton = this.MakeButtonWithIcon("trash-icon.png");
        this.removeUtensilButton.setEnabled(false);
        sideBarPanel.add(this.removeUtensilButton);

        this.editUtensilButton = this.MakeButtonWithIcon("pencil-icon.png");
        this.editUtensilButton.setEnabled(false);
        sideBarPanel.add(this.editUtensilButton);
        this.root.add(sideBarPanel, BorderLayout.WEST);

        this.utensilsTableModel = new NecesariosTableModel("Utensilios");
        this.utensilsTable = new JTable(this.utensilsTableModel);
        this.utensilsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.utensilsTable.getSelectionModel().addListSelectionListener(e ->{
            if (e.getValueIsAdjusting()) {
                return;
            }

            boolean utensilSelected = this.utensilsTable.getSelectedRow() != -1;
            this.removeUtensilButton.setEnabled(utensilSelected);
            this.editUtensilButton.setEnabled(utensilSelected);
        });
        this.utensilsScrollPane = new JScrollPane(this.utensilsTable);
        this.root.add(this.utensilsScrollPane, BorderLayout.CENTER);

        this.ConnectButtonsActionEvents();
    }

    @Override
    public void onDisplay(){
        this.refreshUtensilsTable();
    }

    private Utensilio getSelectedUtensilio() throws Exception {
        int selectedRow = utensilsTable.getSelectedRow();
        if (selectedRow == -1){ return null; }

        String nombre = String.valueOf(this.utensilsTableModel.getValueAt(selectedRow, 0));
        return Recetario.getInstance().getUtensilio(nombre);
    }

    private void refreshUtensilsTable(){
        this.utensilsTableModel.setRowCount(0);
        List<Utensilio> utensilios = new ArrayList<Utensilio>(Recetario.getInstance().getUtensilios());
        utensilios.sort(Comparator.comparing(Utensilio::getNombre, String.CASE_INSENSITIVE_ORDER));

        for (Utensilio u : utensilios){
            Object[] row = new Object[] {u.getNombre(), u.getDisponibilidad()};
            this.utensilsTableModel.addRow(row);
        }
    }

    private void ConnectButtonsActionEvents(){
        this.addUtensilButton.addActionListener(e -> {
            System.out.println("Click!");
            try{
                ContentDialog dialog = new AgregarUtensilioDialog(this.getParent());
                dialog.setVisible(true);
                this.onDisplay();
            }
            catch (Exception exc){
                this.showBasicError(exc);
            }
        });

        this.removeUtensilButton.addActionListener(e -> {
            try{
                Utensilio u = this.getSelectedUtensilio();
                if (u == null) return;
                if (JOptionPane.showConfirmDialog(this.getParent(), "¿Eliminar el utensilio «" + u.getNombre() + "»?",
                        "Eliminar utensilio", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                Recetario.getInstance().eliminarInstrumento(u);
                this.onDisplay();
            }
            catch (Exception exc){
                showBasicError(exc);
            }
        });

        this.editUtensilButton.addActionListener(e -> {
            try{
                Utensilio u = this.getSelectedUtensilio();
                ContentDialog dialog = new EditarUtensilioDialog(this.getParent(), u);
                dialog.setVisible(true);
                this.onDisplay();
            }
            catch (Exception exc){
                this.showBasicError(exc);
            }
        });
    }
}
