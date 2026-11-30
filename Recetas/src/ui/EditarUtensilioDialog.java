package ui;

import control.Recetario;
import logic.Utensilio;

import java.awt.*;

public class EditarUtensilioDialog extends AgregarNecesarioDialog {
    private Utensilio u;

    public EditarUtensilioDialog(Window parent, Utensilio u){
        this.u = u;
        super(parent);
    }

    @Override
    protected void onConfirm(){
        try{
            Recetario.getInstance().editarInstrumento(u, this.NameField.getText(), this.DisponibleField.isSelected());
            this.dispose();
        }
        catch (Exception exc){
            this.showErrorMessage("Error al editar utensilio", exc);
        }
    }
}
