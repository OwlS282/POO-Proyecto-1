package ui;

import control.Recetario;
import logic.Dificultad;
import logic.Receta;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Comparte el listado de administración y el listado de recomendaciones. */
public class RecetasPane extends BasePanel {
    // Un objeto distinto de String permite usar cualquier texto como etiqueta del usuario.
    private static final Object TODAS_ETIQUETAS = new Object() {
        @Override public String toString() { return "Todas las etiquetas"; }
    };
    private JButton agregarRecetaButton, eliminarRecetaButton, editarRecetaButton, verRecetaButton;
    private JTable recetasTable;
    private DefaultTableModel recetasTableModel;
    private List<Receta> recetasMostradas;
    private boolean recomendaciones, actualizandoFiltros;
    private JPanel filtrosPanel;
    private JComboBox<String> duracionFiltro;
    private JComboBox<Object> etiquetaFiltro;
    private JComboBox<Object> dificultadFiltro;
    private JLabel estadoLabel;

    public RecetasPane(LayoutManager layout) { this(layout, false); }

    public RecetasPane(LayoutManager layout, boolean recomendaciones) {
        super(layout);
        this.recomendaciones = recomendaciones;
        filtrosPanel.setVisible(recomendaciones);
        agregarRecetaButton.setVisible(!recomendaciones);
        eliminarRecetaButton.setVisible(!recomendaciones);
        editarRecetaButton.setVisible(!recomendaciones);
    }

    @Override protected void init() {
        // BasePanel llama init desde su constructor: inicializar aquí las colecciones.
        recetasMostradas = new ArrayList<>();
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        barra.add(MakeGoHomeButton());
        agregarRecetaButton = MakeButtonWithIcon("add-button.png");
        eliminarRecetaButton = MakeButtonWithIcon("trash-icon.png");
        editarRecetaButton = MakeButtonWithIcon("pencil-icon.png");
        verRecetaButton = MakeButtonWithIcon("eye-icon.png");
        agregarRecetaButton.setToolTipText("Agregar receta");
        eliminarRecetaButton.setToolTipText("Eliminar receta");
        editarRecetaButton.setToolTipText("Editar receta");
        verRecetaButton.setToolTipText("Ver receta");
        barra.add(agregarRecetaButton); barra.add(eliminarRecetaButton);
        barra.add(editarRecetaButton); barra.add(verRecetaButton);
        root.add(barra, BorderLayout.WEST);

        recetasTableModel = new DefaultTableModel(
                new Object[]{"Receta", "Horas", "Dificultad", "Elementos faltantes"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        recetasTable = new JTable(recetasTableModel);
        recetasTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recetasTable.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        root.add(new JScrollPane(recetasTable), BorderLayout.CENTER);

        filtrosPanel = new JPanel();
        filtrosPanel.setLayout(new BoxLayout(filtrosPanel, BoxLayout.Y_AXIS));
        duracionFiltro = new JComboBox<>(new String[]{"Todas las duraciones", Recetario.DURACION_CORTA,
                Recetario.DURACION_MEDIA, Recetario.DURACION_LARGA});
        dificultadFiltro = new JComboBox<>();
        dificultadFiltro.addItem("Todas las dificultades");
        for (Dificultad d : Dificultad.values()) dificultadFiltro.addItem(d);
        etiquetaFiltro = new JComboBox<>(new Object[]{TODAS_ETIQUETAS});
        agregarFiltro("Duración", duracionFiltro);
        agregarFiltro("Dificultad", dificultadFiltro);
        agregarFiltro("Etiqueta", etiquetaFiltro);
        JButton limpiar = new JButton("Quitar filtros");
        limpiar.addActionListener(e -> {
            actualizandoFiltros = true;
            duracionFiltro.setSelectedIndex(0); dificultadFiltro.setSelectedIndex(0); etiquetaFiltro.setSelectedIndex(0);
            actualizandoFiltros = false;
            refreshRecetasTable();
        });
        filtrosPanel.add(limpiar);
        JLabel ayuda = new JLabel("Sin duración indicada: se muestra al elegir todas las duraciones.");
        ayuda.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        filtrosPanel.add(ayuda);
        duracionFiltro.addActionListener(e -> filtrar());
        dificultadFiltro.addActionListener(e -> filtrar());
        etiquetaFiltro.addActionListener(e -> filtrar());
        root.add(filtrosPanel, BorderLayout.NORTH);
        estadoLabel = new JLabel(" ");
        estadoLabel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        root.add(estadoLabel, BorderLayout.SOUTH);

        agregarRecetaButton.addActionListener(e -> abrirReceta(null, false));
        editarRecetaButton.addActionListener(e -> { if (getSelectedReceta() != null) abrirReceta(getSelectedReceta(), false); });
        verRecetaButton.addActionListener(e -> { if (getSelectedReceta() != null) abrirReceta(getSelectedReceta(), true); });
        eliminarRecetaButton.addActionListener(e -> {
            Receta seleccionada = getSelectedReceta();
            if (seleccionada == null) return;
            int respuesta = JOptionPane.showConfirmDialog(getParent(),
                    "¿Eliminar permanentemente la receta «" + seleccionada.getNombre() + "»?",
                    "Eliminar receta", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (respuesta == JOptionPane.YES_OPTION) {
                Recetario.getInstance().eliminarReceta(seleccionada);
                onDisplay();
            }
        });
        actualizarBotones();
    }

    private void agregarFiltro(String nombre, JComponent control) {
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        JLabel label = new JLabel(nombre + ":"); label.setLabelFor(control);
        fila.add(label, BorderLayout.WEST); fila.add(control, BorderLayout.CENTER);
        filtrosPanel.add(fila);
    }

    private void filtrar() { if (!actualizandoFiltros) refreshRecetasTable(); }

    private void actualizarBotones() {
        boolean seleccion = recetasTable.getSelectedRow() >= 0;
        eliminarRecetaButton.setEnabled(seleccion);
        editarRecetaButton.setEnabled(seleccion); verRecetaButton.setEnabled(seleccion);
    }

    private Receta getSelectedReceta() {
        int fila = recetasTable.getSelectedRow();
        return fila < 0 ? null : recetasMostradas.get(recetasTable.convertRowIndexToModel(fila));
    }

    private void abrirReceta(Receta receta, boolean soloLectura) {
        try {
            new RecetaDialog(getParent(), receta, soloLectura).setVisible(true);
            onDisplay();
        } catch (Exception exc) { showBasicError(exc); }
    }

    @Override public void onDisplay() {
        Object anterior = etiquetaFiltro.getSelectedIndex() > 0 ? etiquetaFiltro.getSelectedItem() : null;
        actualizandoFiltros = true;
        etiquetaFiltro.removeAllItems(); etiquetaFiltro.addItem(TODAS_ETIQUETAS);
        for (String etiqueta : Recetario.getInstance().verEtiquetas()) etiquetaFiltro.addItem(etiqueta);
        if (anterior != null) {
            for (int i = 1; i < etiquetaFiltro.getItemCount(); i++) {
                if (anterior.equals(etiquetaFiltro.getItemAt(i))) etiquetaFiltro.setSelectedIndex(i);
            }
        }
        actualizandoFiltros = false;
        refreshRecetasTable();
    }

    private void refreshRecetasTable() {
        if (recomendaciones) {
            String duracion = duracionFiltro.getSelectedIndex() > 0 ? (String) duracionFiltro.getSelectedItem() : null;
            Dificultad dificultad = dificultadFiltro.getSelectedItem() instanceof Dificultad
                    ? (Dificultad) dificultadFiltro.getSelectedItem() : null;
            String etiqueta = etiquetaFiltro.getSelectedIndex() > 0 ? (String) etiquetaFiltro.getSelectedItem() : null;
            recetasMostradas = Recetario.getInstance().filtrarRecetas(duracion, dificultad, etiqueta);
        } else {
            recetasMostradas = new ArrayList<>(Recetario.getInstance().getRecetas());
            recetasMostradas.sort(Comparator.comparing(Receta::getNombre, String.CASE_INSENSITIVE_ORDER));
        }
        recetasTableModel.setRowCount(0);
        for (Receta r : recetasMostradas) recetasTableModel.addRow(new Object[]{r.getNombre(),
                r.getDuracion() == null ? "Sin indicar" : r.getDuracion(), r.getDificultad(),
                r.ingredientesFaltantes() + r.utensiliosFaltantes()});
        estadoLabel.setText(recetasMostradas.isEmpty() ? "No hay recetas para mostrar."
                : recetasMostradas.size() + " receta(s)" + (recomendaciones ? " · Ordenadas por elementos faltantes" : ""));
        actualizarBotones();
    }
}
