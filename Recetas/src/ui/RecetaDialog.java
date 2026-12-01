package ui;

import control.Recetario;
import logic.Cantidades;
import logic.Dificultad;
import logic.Receta;
import logic.Utensilio;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Una sola ventana para agregar, editar y consultar una receta. */
public class RecetaDialog extends ContentDialog {
    private final Receta original;
    private final boolean soloLectura;
    private final List<Cantidades> ingredientes = new ArrayList<>();
    private final List<Utensilio> utensilios = new ArrayList<>();
    private final List<String> etiquetas = new ArrayList<>();
    private final List<String> fotos = new ArrayList<>();
    private JTextField nombreField, duracionField, porcionesField;
    private JComboBox<Dificultad> dificultadField;
    private JTextArea procedimientoField;
    private ListaSeleccionablePanel<Cantidades> ingredientesPanel;
    private DefaultListModel<String> fotosModel;
    private JList<String> fotosList;
    private JLabel fotoPreview, errorLabel;

    public RecetaDialog(Window parent, Receta receta, boolean soloLectura) {
        super(parent, soloLectura ? "Ver receta" : receta == null ? "Agregar receta" : "Editar receta", !soloLectura);
        if (soloLectura && receta == null) throw new IllegalArgumentException("Seleccione una receta.");
        this.original = receta; this.soloLectura = soloLectura;
        if (receta != null) {
            // Cantidades es mutable: copiar cada cantidad, conservando la referencia al ingrediente.
            for (Cantidades c : receta.getIngredientes()) {
                ingredientes.add(new Cantidades(c.getCantidad(), c.getIngrediente()));
            }
            utensilios.addAll(receta.getUtensilios());
            etiquetas.addAll(receta.getEtiquetas()); fotos.addAll(receta.getFotos());
        }
        initializeDialog();
        JButton cancelar = new JButton(soloLectura ? "Cerrar" : "Cancelar");
        cancelar.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelar.addActionListener(e -> dispose());
        MainPanel.add(cancelar); MainPanel.add(Box.createVerticalStrut(8));
        if (!soloLectura) {
            ConfirmarButton.setText("Guardar receta");
            getRootPane().setDefaultButton(ConfirmarButton);
        }
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), pantalla.width), Math.min(getHeight(), pantalla.height));
        setLocationRelativeTo(parent);
    }

    @Override protected void initialize() {
        Contents.setLayout(new BorderLayout(8, 10));
        Contents.setPreferredSize(new Dimension(710, 520));
        JPanel campos = new JPanel(new GridBagLayout());
        nombreField = new JTextField(original == null ? "" : original.getNombre(), 30);
        duracionField = new JTextField(original == null || original.getDuracion() == null ? "" : original.getDuracion().toString(), 12);
        porcionesField = new JTextField(original == null || original.getPorciones() == null ? "" : original.getPorciones().toString(), 12);
        dificultadField = new JComboBox<>(Dificultad.values());
        if (original != null) dificultadField.setSelectedItem(original.getDificultad());
        nombreField.setEditable(!soloLectura); duracionField.setEditable(!soloLectura);
        porcionesField.setEditable(!soloLectura); dificultadField.setEnabled(!soloLectura);
        agregarCampo(campos, 0, "Nombre *", nombreField);
        agregarCampo(campos, 1, "Duración en horas (opcional)", duracionField);
        agregarCampo(campos, 2, "Porciones (opcional)", porcionesField);
        agregarCampo(campos, 3, "Dificultad *", dificultadField);
        Contents.add(campos, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        ingredientesPanel = new ListaSeleccionablePanel<>(ListaSeleccionablePanel.Type.INGREDIENTE, ingredientes, soloLectura);
        pestanas.addTab("Ingredientes *", ingredientesPanel);
        pestanas.addTab("Utensilios", new ListaSeleccionablePanel<>(ListaSeleccionablePanel.Type.UTENSILIO, utensilios, soloLectura));
        procedimientoField = new JTextArea(original == null ? "" : original.getDescripcion(), 8, 40);
        procedimientoField.setLineWrap(true); procedimientoField.setWrapStyleWord(true);
        procedimientoField.setEditable(!soloLectura); procedimientoField.setCaretPosition(0);
        pestanas.addTab("Procedimiento *", new JScrollPane(procedimientoField));
        pestanas.addTab("Etiquetas", new ListaSeleccionablePanel<>(ListaSeleccionablePanel.Type.ETIQUETA, etiquetas, soloLectura));
        pestanas.addTab("Fotos", crearPanelFotos());
        Contents.add(pestanas, BorderLayout.CENTER);
        errorLabel = new JLabel(soloLectura ? " " : "* Obligatorio. Puede dejar duración y porciones en blanco.");
        Contents.add(errorLabel, BorderLayout.SOUTH);
    }

    private void agregarCampo(JPanel panel, int fila, String texto, JComponent control) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila; c.gridx = 0; c.anchor = GridBagConstraints.WEST; c.insets = new Insets(3, 0, 3, 12);
        JLabel label = new JLabel(texto); label.setLabelFor(control); panel.add(label, c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(control, c);
    }

    private JPanel crearPanelFotos() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        fotosModel = new DefaultListModel<>();
        fotosList = new JList<>(fotosModel); fotosList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fotosList.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                label.setText(new File(value.toString()).getName()); label.setToolTipText(value.toString());
                return label;
            }
        });
        JScrollPane lista = new JScrollPane(fotosList); lista.setPreferredSize(new Dimension(210, 180));
        panel.add(lista, BorderLayout.WEST);
        fotoPreview = new JLabel("No hay foto seleccionada", SwingConstants.CENTER);
        fotoPreview.setPreferredSize(new Dimension(390, 240));
        panel.add(new JScrollPane(fotoPreview), BorderLayout.CENTER);
        fotosList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) mostrarFoto(); });
        if (!soloLectura) {
            JButton agregar = new JButton("Agregar fotos");
            JButton quitar = new JButton("Eliminar foto seleccionada"); quitar.setEnabled(false);
            fotosList.addListSelectionListener(e -> quitar.setEnabled(fotosList.getSelectedIndex() >= 0));
            agregar.addActionListener(e -> seleccionarFotos());
            quitar.addActionListener(e -> {
                int indice = fotosList.getSelectedIndex(); if (indice < 0) return;
                if (JOptionPane.showConfirmDialog(this, "¿Quitar esta foto de la receta?",
                        "Eliminar foto", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    fotos.remove(indice); actualizarFotos();
                }
            });
            JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
            botones.add(agregar); botones.add(quitar); panel.add(botones, BorderLayout.SOUTH);
        }
        actualizarFotos();
        return panel;
    }

    private void seleccionarFotos() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Agregar fotos a la receta"); chooser.setMultiSelectionEnabled(true);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Imágenes (PNG, JPG, GIF, BMP)", "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showDialog(this, "Agregar fotos") != JFileChooser.APPROVE_OPTION) return;
        try { agregarFotos(chooser.getSelectedFiles()); }
        catch (IOException exc) { showErrorMessage("No se pudieron agregar las fotos", exc); }
    }

    /** Valida el lote antes de asociarlo al borrador; no modifica los archivos originales. */
    void agregarFotos(File[] archivos) throws IOException {
        if (soloLectura) throw new IllegalStateException("La receta está en modo de consulta.");
        List<String> nuevas = new ArrayList<>();
        for (File archivo : archivos) {
            String ruta = archivo.getCanonicalPath();
            if (!archivo.isFile() || ImageIO.read(archivo) == null) throw new IOException("No es una imagen legible: " + archivo.getName());
            if (!fotos.contains(ruta) && !nuevas.contains(ruta)) nuevas.add(ruta);
        }
        fotos.addAll(nuevas); actualizarFotos();
    }

    private void actualizarFotos() {
        fotosModel.clear();
        for (String foto : fotos) fotosModel.addElement(foto);
        if (!fotos.isEmpty()) fotosList.setSelectedIndex(0);
        else mostrarFoto();
    }

    private void mostrarFoto() {
        fotoPreview.setIcon(null); fotoPreview.setText("No hay foto seleccionada");
        String ruta = fotosList.getSelectedValue(); if (ruta == null) return;
        try {
            BufferedImage imagen = ImageIO.read(new File(ruta));
            if (imagen == null) throw new IOException("Formato no compatible");
            double escala = Math.min(1, Math.min(380.0 / imagen.getWidth(), 235.0 / imagen.getHeight()));
            int ancho = Math.max(1, (int) (imagen.getWidth() * escala));
            int alto = Math.max(1, (int) (imagen.getHeight() * escala));
            fotoPreview.setIcon(new ImageIcon(imagen.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)));
            fotoPreview.setText("");
        } catch (IOException exc) { fotoPreview.setText("La foto no está disponible en su ruta."); }
    }

    /** Construye el borrador sin cambiar la receta registrada. */
    Receta crearBorrador() {
        Integer porciones = null; Double duracion = null;
        try {
            if (!porcionesField.getText().trim().isEmpty()) porciones = Integer.valueOf(porcionesField.getText().trim());
        } catch (NumberFormatException exc) { throw new IllegalArgumentException("Las porciones deben ser un número entero positivo."); }
        try {
            if (!duracionField.getText().trim().isEmpty()) duracion = Double.valueOf(duracionField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException exc) { throw new IllegalArgumentException("La duración debe ser un número de horas, por ejemplo 0.5."); }
        if (duracion != null && !Double.isFinite(duracion)) throw new IllegalArgumentException("La duración debe ser un número finito.");
        Receta borrador = new Receta(nombreField.getText().trim(), porciones, procedimientoField.getText().trim(),
                duracion, (Dificultad) dificultadField.getSelectedItem());
        for (Cantidades c : ingredientes) borrador.agregarIngrediente(c.getIngrediente(), c.getCantidad());
        borrador.setUtensilios(new TreeSet<>(utensilios));
        for (String etiqueta : etiquetas) borrador.agregarEtiqueta(etiqueta);
        for (String foto : fotos) borrador.agregarFoto(foto);
        return borrador;
    }

    @Override protected void onConfirm() {
        if (soloLectura) return;
        try {
            if (!ingredientesPanel.finalizarEdicion()) return;
            Recetario.getInstance().guardarReceta(original, crearBorrador());
            dispose();
        } catch (IllegalArgumentException exc) {
            errorLabel.setForeground(new Color(160, 25, 25));
            errorLabel.setText(exc.getMessage());
            errorLabel.setToolTipText(exc.getMessage());
        }
    }
}
