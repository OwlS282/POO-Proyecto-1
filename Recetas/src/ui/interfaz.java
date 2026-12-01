package ui;

import javax.swing.*;
import java.awt.*;

public class Interfaz {
    private static Interfaz instance;
    private JPanel mainWindowPanel;
    private CardLayout cardLayout;

    private HomePane homePanel;
    private UtensilsPane utensilsPanel;
    private IngredientsPane ingredientsPanel;
    private RecetasPane recetasPanel;
    private RecetasPane queCocinarPanel;

    private Interfaz(){
        this.cardLayout = new CardLayout();
        this.mainWindowPanel = new JPanel(cardLayout);

        this.homePanel = new HomePane(new BorderLayout());
        mainWindowPanel.add(homePanel.getRoot(), "HOME");

        this.utensilsPanel = new UtensilsPane(new BorderLayout());
        mainWindowPanel.add(utensilsPanel.getRoot(), "UTENSILS");

        this.ingredientsPanel = new IngredientsPane(new BorderLayout());
        mainWindowPanel.add(ingredientsPanel.getRoot(), "INGREDIENTS");

        this.recetasPanel = new RecetasPane(new BorderLayout());
        mainWindowPanel.add(recetasPanel.getRoot(), "RECETAS");

        this.queCocinarPanel = new RecetasPane(new BorderLayout(), true);
        mainWindowPanel.add(queCocinarPanel.getRoot(), "QUE_COCINAR");
    }

    public static Interfaz getInstance(){
        if (instance == null){
            instance = new Interfaz();
        }
        return instance;
    }

    public JPanel getRoot(){
        return this.mainWindowPanel;
    }

    public void showPanel(String panelName){
        cardLayout.show(mainWindowPanel, panelName);
        switch (panelName){
            case "UTENSILS":
                utensilsPanel.onDisplay();
                break;
            case "INGREDIENTS":
                ingredientsPanel.onDisplay();
                break;
            case "QUE_COCINAR":
                queCocinarPanel.onDisplay();
                break;
            case "RECETAS":
                recetasPanel.onDisplay();
                break;
        }
    }
}
