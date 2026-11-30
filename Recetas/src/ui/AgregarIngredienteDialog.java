package ui;

import control.Recetario;

import java.awt.*;

public class AgregarIngredienteDialog extends AgregarNecesarioDialog {
    public AgregarIngredienteDialog(Window parent){
        super(parent);
    }

    @Override
    protected void onConfirm(){
        try{
            Recetario.getInstance().agregarIngrediente(this.NameField.getText(), this.DisponibleField.isSelected());
            this.dispose();
        }
        catch (Exception exc){
            this.showErrorMessage("Error al crear ingrediente", exc);
        }
    }
}
