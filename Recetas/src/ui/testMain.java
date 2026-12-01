package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import control.Recetario;
import ui.Interfaz;

public class testMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Recetario.getInstance().cargarDatos();
            }
            catch (Exception exc) {
                JOptionPane.showMessageDialog(null, "No se pudieron cargar los datos. El archivo se conserva sin cambios.\n"
                        + exc.getMessage(), "Error al cargar", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JFrame frame = new JFrame("Recetario");

            Interfaz interfaz = Interfaz.getInstance();
            frame.setContentPane(interfaz.getRoot());
            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    try {
                        Recetario.getInstance().guardarDatos();
                    }
                    catch (Exception exc) {
                        JOptionPane.showMessageDialog(frame, "No se pudieron guardar los datos. La ventana seguirá abierta.\n"
                                + exc.getMessage(), "Error al guardar", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    frame.dispose();
                }
            });

            frame.pack();
            frame.setMinimumSize(new Dimension(600, 400));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
