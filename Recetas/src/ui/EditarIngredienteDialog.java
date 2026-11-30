package ui;

import control.Recetario;
import logic.Ingrediente;

import java.awt.*;

public class EditarIngredienteDialog extends AgregarNecesarioDialog {
    private Ingrediente u;

    public EditarIngredienteDialog(Window parent, Ingrediente u){
        this.u = u;
        super(parent);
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
