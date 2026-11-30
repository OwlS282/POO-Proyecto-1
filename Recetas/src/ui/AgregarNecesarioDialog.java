package ui;

import control.Recetario;

import javax.swing.*;
import java.awt.*;

public abstract class AgregarNecesarioDialog extends ContentDialog {
    protected JTextField NameField;
    protected JCheckBox DisponibleField;

    public AgregarNecesarioDialog(Window parent){
        super(parent, "Agregar Necesario", true);
        this.initializeDialog();
    }

    @Override
    protected void initialize(){
        this.NameField = new JTextField(20);
        this.DisponibleField = new JCheckBox();
        this.DisponibleField.setSelected(true);

        this.Contents.add(new JLabel("Nombre: "));
        this.Contents.add(this.NameField);
        this.Contents.add(Box.createVerticalStrut(10));
        this.Contents.add(new JLabel("Disponibilidad: "));
        this.Contents.add(this.DisponibleField);
    }
}
