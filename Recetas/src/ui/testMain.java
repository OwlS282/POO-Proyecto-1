package ui;

import javax.swing.*;
import java.awt.*;
import ui.Interfaz;

public class testMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Recetario");

            Interfaz interfaz = Interfaz.getInstance();

            frame.setContentPane(interfaz.getRoot());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.pack();
            frame.setMinimumSize(new Dimension(600, 400));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
