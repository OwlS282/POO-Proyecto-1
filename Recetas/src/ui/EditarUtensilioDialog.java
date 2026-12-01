package ui;

import control.Recetario;
import logic.Utensilio;

import java.awt.*;

public class EditarUtensilioDialog extends AgregarNecesarioDialog {
    private Utensilio u;

    public EditarUtensilioDialog(Window parent, Utensilio u){
        super(parent);
        this.u = u;
        setTitle("Editar utensilio");
        this.NameField.setText(u.getNombre());
        this.DisponibleField.setSelected(u.getDisponibilidad());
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
