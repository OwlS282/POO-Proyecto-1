package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import control.Recetario;
import ui.Interfaz;

public class testMain {
    public static void main(String[] args) {
        try {
            Recetario.getInstance().cargarDatos();
        }
        catch (Exception exc){
            exc.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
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
                        exc.printStackTrace();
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
