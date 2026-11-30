package ui;

import control.Recetario;

import java.awt.*;

public class AgregarUtensilioDialog extends AgregarNecesarioDialog{
    public AgregarUtensilioDialog(Window parent){
        super(parent);
    }
    @Override
    protected void onConfirm(){
        try{
            Recetario.getInstance().agregarInstrumento(this.NameField.getText(), this.DisponibleField.isSelected());
            this.dispose();
        }
        catch (Exception exc){
            this.showErrorMessage("Error al crear utensilio", exc);
        }
    }
}
