package ui;

import control.Recetario;
import logic.Ingrediente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class IngredientsPane extends BasePanel {
    private JButton addIngredientButton;
    private JButton removeIngredientButton;
    private JButton editIngredientButton;

    private JScrollPane ingredientsScrollPane;
    private JTable ingredientsTable;
    private DefaultTableModel ingredientsTableModel;

    public IngredientsPane(LayoutManager rootLayout) {
        super(rootLayout);
    }

    @Override
    protected void init() {
        JPanel sideBarPanel = new JPanel();

        sideBarPanel.setLayout(new BoxLayout(sideBarPanel, BoxLayout.Y_AXIS));
        sideBarPanel.add(this.MakeGoHomeButton());

        this.addIngredientButton = this.MakeButtonWithIcon("add-button.png");
        sideBarPanel.add(this.addIngredientButton);

        this.removeIngredientButton = this.MakeButtonWithIcon("trash-icon.png");
        this.removeIngredientButton.setEnabled(false);
        sideBarPanel.add(this.removeIngredientButton);

        this.editIngredientButton = this.MakeButtonWithIcon("pencil-icon.png");
        this.editIngredientButton.setEnabled(false);
        sideBarPanel.add(this.editIngredientButton);

        this.root.add(sideBarPanel, BorderLayout.WEST);

        this.ingredientsTableModel = new NecesariosTableModel("Ingredientes");
        this.ingredientsTable = new JTable(this.ingredientsTableModel);
        this.ingredientsTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        this.ingredientsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            boolean ingredientSelected =
                    this.ingredientsTable.getSelectedRow() != -1;

            this.removeIngredientButton.setEnabled(ingredientSelected);
            this.editIngredientButton.setEnabled(ingredientSelected);
        });

        this.ingredientsScrollPane = new JScrollPane(this.ingredientsTable);
        this.root.add(this.ingredientsScrollPane, BorderLayout.CENTER);

        this.ConnectButtonsActionEvents();
    }

    @Override
    public void onDisplay() {
        this.refreshIngredientsTable();
    }

    private Ingrediente getSelectedIngrediente() throws Exception {
        int selectedRow = ingredientsTable.getSelectedRow();

        if (selectedRow == -1) {
            return null;
        }

        String nombre = String.valueOf(
                this.ingredientsTableModel.getValueAt(selectedRow, 0)
        );

        return Recetario.getInstance().getIngrediente(nombre);
    }

    private void refreshIngredientsTable() {
        this.ingredientsTableModel.setRowCount(0);

        List<Ingrediente> ingredientes = new ArrayList<Ingrediente>(Recetario.getInstance().getIngredientes());
        ingredientes.sort(Comparator.comparing(Ingrediente::getNombre, String.CASE_INSENSITIVE_ORDER));

        for (Ingrediente i : ingredientes) {
            Object[] row = new Object[] {
                    i.getNombre(),
                    i.getDisponibilidad()
            };

            this.ingredientsTableModel.addRow(row);
        }
    }

    private void ConnectButtonsActionEvents() {
        this.addIngredientButton.addActionListener(e -> {
            System.out.println("Click!");

            try {
                ContentDialog dialog =
                        new AgregarIngredienteDialog(this.getParent());

                dialog.setVisible(true);
                this.onDisplay();
            }
            catch (Exception exc) {
                this.showBasicError(exc);
            }
        });

        this.removeIngredientButton.addActionListener(e -> {
            try {
                Ingrediente i = this.getSelectedIngrediente();
                if (i == null) return;
                if (JOptionPane.showConfirmDialog(this.getParent(), "¿Eliminar el ingrediente «" + i.getNombre() + "»?",
                        "Eliminar ingrediente", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                Recetario.getInstance().eliminarIngrediente(i);
                this.onDisplay();
            }
            catch (Exception exc) {
                showBasicError(exc);
            }
        });

        this.editIngredientButton.addActionListener(e -> {
            try {
                Ingrediente i = this.getSelectedIngrediente();

                ContentDialog dialog =
                        new EditarIngredienteDialog(this.getParent(), i);

                dialog.setVisible(true);
                this.onDisplay();
            }
            catch (Exception exc) {
                showBasicError(exc);
            }
        });
    }
}
