package ui;

import control.Recetario;
import logic.Receta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RecetasPane extends BasePanel {
    private JButton agregarRecetaButton;
    private JButton eliminarRecetaButton;
    private JButton editarRecetaButton;
    private JButton verRecetaButton;

    private JScrollPane recetasScrollPane;
    private JTable recetasTable;
    private DefaultTableModel recetasTableModel;

    public RecetasPane(LayoutManager rootLayout) {
        super(rootLayout);
    }

    @Override
    protected void init() {
        JPanel sideBarPanel = new JPanel();

        sideBarPanel.setLayout(new BoxLayout(sideBarPanel, BoxLayout.Y_AXIS));
        sideBarPanel.add(this.MakeGoHomeButton());

        this.agregarRecetaButton = this.MakeButtonWithIcon("add-button.png");
        sideBarPanel.add(this.agregarRecetaButton);

        this.eliminarRecetaButton = this.MakeButtonWithIcon("trash-icon.png");
        this.eliminarRecetaButton.setEnabled(false);
        sideBarPanel.add(this.eliminarRecetaButton);

        this.editarRecetaButton = this.MakeButtonWithIcon("pencil-icon.png");
        this.editarRecetaButton.setEnabled(false);
        sideBarPanel.add(this.editarRecetaButton);

        this.verRecetaButton = this.MakeButtonWithIcon("eye-icon.png");
        this.verRecetaButton.setEnabled(false);
        sideBarPanel.add(this.verRecetaButton);

        this.root.add(sideBarPanel, BorderLayout.WEST);

        this.recetasTableModel = new DefaultTableModel(
                new Object[]{"Recetas"}, 0
        );

        this.recetasTable = new JTable(this.recetasTableModel);
        this.recetasTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        this.recetasTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            boolean recetaSeleccionada =
                    this.recetasTable.getSelectedRow() != -1;

            this.eliminarRecetaButton.setEnabled(recetaSeleccionada);
            this.editarRecetaButton.setEnabled(recetaSeleccionada);
            this.verRecetaButton.setEnabled(recetaSeleccionada);
        });

        this.recetasScrollPane = new JScrollPane(this.recetasTable);
        this.root.add(this.recetasScrollPane, BorderLayout.CENTER);

        this.ConnectButtonsActionEvents();
    }

    @Override
    public void onDisplay() {
        this.refreshRecetasTable();
    }

    private Receta getSelectedReceta() throws Exception {
        int selectedRow = this.recetasTable.getSelectedRow();

        if (selectedRow == -1) {
            return null;
        }

        String nombre = String.valueOf(
                this.recetasTableModel.getValueAt(selectedRow, 0)
        );

        return Recetario.getInstance().getReceta(nombre);
    }

    private void refreshRecetasTable() {
        this.recetasTableModel.setRowCount(0);

        List<Receta> recetas = new ArrayList<>(
                Recetario.getInstance().getRecetas()
        );
        recetas.sort(
                Comparator.comparing(
                        Receta::getNombre,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        for (Receta r : recetas) {
            Object[] row = new Object[]{
                    r.getNombre()
            };

            this.recetasTableModel.addRow(row);
        }
    }

    private void ConnectButtonsActionEvents() {
        this.agregarRecetaButton.addActionListener(e -> {
            try {
                // Cambiar de panel a uno con una receta recien creada seleccionada. Usa el mismo que editarRecetaButton.
                this.onDisplay();
            }
            catch (Exception exc) {
                this.showBasicError(exc);
            }
        });

        this.eliminarRecetaButton.addActionListener(e -> {
            try {
                Receta r = this.getSelectedReceta();
                if (r == null) {
                    return;
                }
                Recetario.getInstance().eliminarReceta(r);
                this.onDisplay();
            }
            catch (Exception exc) {
                this.showBasicError(exc);
            }
        });

        this.editarRecetaButton.addActionListener(e -> {
            try {
                Receta r = this.getSelectedReceta();
                // Cambiar de panel a una con la receta seleccionada. Usa el mismo que addRecetaButton.
                this.onDisplay();
            }
            catch (Exception exc) {
                this.showBasicError(exc);
            }
        });

        this.verRecetaButton.addActionListener(e -> {
            try{
                Receta r = this.getSelectedReceta();
                // Cambiar de panel a una con la receta seleccionada. Usa el mismo que editarRecetaButton. PERO hacerlo readonly.
            }
            catch (Exception exc){
                this.showBasicError(exc);
            }
        });
    }
}