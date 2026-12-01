package ui;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.DirectoryStream;
import java.util.ArrayList;
import java.util.List;

public abstract class BasePanel {
    protected final int imgDimensions = 50;
    protected JPanel root;
    protected abstract void init();
    public abstract void onDisplay();

    public BasePanel(LayoutManager rootLayout){
        this.root = new JPanel();
        this.root.setLayout(rootLayout);
        this.init();
    }

    protected JLabel MakeImageLabel(String imgPath, int width, int height){
        JLabel base = new JLabel();

        ImageIcon icon = cargarIcono(imgPath);
        Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        base.setIcon(new ImageIcon(scaled));
        // center it?

        return base;
    }
    protected JLabel MakeImageLabel(String imgPath){
        return this.MakeImageLabel(imgPath, this.imgDimensions, this.imgDimensions);
    }
    protected JButton MakeGoHomeButton(){
        JButton button = new JButton();
        ImageIcon icon = cargarIcono("back-icon.png");
        Image scaled = icon.getImage().getScaledInstance(this.imgDimensions, this.imgDimensions, Image.SCALE_SMOOTH);
        button.setIcon(new ImageIcon(scaled));
        button.addActionListener(e -> {
            Interfaz.getInstance().showPanel("HOME");
        });

        return button;
    }
    protected JButton MakeButtonWithIcon(String imgPath){
        JButton button = new JButton();
        ImageIcon icon = cargarIcono(imgPath);
        Image scaled = icon.getImage().getScaledInstance(this.imgDimensions, this.imgDimensions, Image.SCALE_SMOOTH);
        button.setIcon(new ImageIcon(scaled));

        return button;
    }

    private ImageIcon cargarIcono(String nombre) {
    	URL recurso = getClass().getResource("/resources/" + nombre);
    	if (recurso == null)
    		recurso = getClass().getResource("/" + nombre);
        if (recurso != null) return new ImageIcon(recurso);

        // VS Code puede compilar las clases en su caché sin copiar los recursos.
        // Admitir ejecución desde Recetas, la raíz del proyecto o su carpeta contenedora.
        Path trabajo = Path.of("").toAbsolutePath();
        List<Path> carpetas = new ArrayList<>();
        carpetas.add(trabajo.resolve("resources"));
        carpetas.add(trabajo.resolve("Recetas").resolve("resources"));
        for (Path carpeta : carpetas) {
            Path archivo = carpeta.resolve(nombre);
            if (Files.isRegularFile(archivo)) return new ImageIcon(archivo.toString());
        }
        try (DirectoryStream<Path> hijos = Files.newDirectoryStream(trabajo)) {
            for (Path hijo : hijos) {
                Path archivo = hijo.resolve("Recetas").resolve("resources").resolve(nombre);
                if (Files.isRegularFile(archivo)) return new ImageIcon(archivo.toString());
            }
        } catch (IOException exc) {
            throw new IllegalStateException("No se pudo acceder a los recursos del proyecto: " + trabajo, exc);
        }
        throw new IllegalStateException("No se encontró el icono «" + nombre
                + "». Conserve Recetas/resources y abra Recetario.code-workspace. Directorio actual: " + trabajo);
    }

    protected void showBasicError(Exception exc){
        JOptionPane.showMessageDialog(this.root, exc.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
    protected Window getParent(){
        return SwingUtilities.getWindowAncestor(this.root);
    }
    public JPanel getRoot(){
        return this.root;
    }
}
