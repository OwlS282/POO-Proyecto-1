package ui;

import jdk.jshell.spi.ExecutionControl;

import javax.swing.*;
import java.awt.*;
import java.lang.String;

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

        ImageIcon icon = new ImageIcon(getClass().getResource("/" + imgPath));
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
        ImageIcon icon = new ImageIcon(getClass().getResource("/back-icon.png"));
        Image scaled = icon.getImage().getScaledInstance(this.imgDimensions, this.imgDimensions, Image.SCALE_SMOOTH);
        button.setIcon(new ImageIcon(scaled));
        button.addActionListener(e -> {
            Interfaz.getInstance().showPanel("HOME");
        });

        return button;
    }
    protected JButton MakeButtonWithIcon(String imgPath){
        JButton button = new JButton();
        ImageIcon icon = new ImageIcon(getClass().getResource("/" + imgPath));
        Image scaled = icon.getImage().getScaledInstance(this.imgDimensions, this.imgDimensions, Image.SCALE_SMOOTH);
        button.setIcon(new ImageIcon(scaled));

        return button;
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
