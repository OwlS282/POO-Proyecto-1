package ui;

import control.Recetario;
import logic.Ingrediente;

import java.awt.*;

public class EditarIngredienteDialog extends AgregarNecesarioDialog {
    private Ingrediente u;

    public EditarIngredienteDialog(Window parent, Ingrediente u){
        super(parent);
        this.u = u;
        setTitle("Editar ingrediente");
        this.NameField.setText(u.getNombre());
        this.DisponibleField.setSelected(u.getDisponibilidad());
    }

    @Override
    protected void onConfirm(){
        try{
            Recetario.getInstance().editarIngrediente(u, this.NameField.getText(), this.DisponibleField.isSelected());
            this.dispose();
        }
        catch (Exception exc){
            this.showErrorMessage("Error al editar ingrediente", exc);
        }
    }
}
