package ui;

import javax.swing.*;
import java.awt.*;

public class HomePane extends BasePanel {
    JButton whatToCookButton;
    JButton recipesButton;
    JButton inventoryButton;
    JButton utensilsButton;

    public HomePane(LayoutManager rootLayout){
        super(rootLayout);
        this.root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    }

    @Override
    protected void init(){
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel titleImg = this.MakeImageLabel("tomato-food-icon-classic.png");
        titleImg.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(titleImg);

        JLabel title = new JLabel("Recetario");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(title);

        this.root.add(headerPanel, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        JPanel button1Panel = new JPanel();
        button1Panel.setLayout(new BoxLayout(button1Panel, BoxLayout.Y_AXIS));
        JLabel imgButton1 = this.MakeImageLabel("chef-knife-food-icon-classic.png");
        imgButton1.setAlignmentX(Component.CENTER_ALIGNMENT);
        button1Panel.add(imgButton1);
        JButton button1 = new JButton("Que Cocinar");
        button1.setAlignmentX(Component.CENTER_ALIGNMENT);
        button1Panel.add(button1);
        buttonsPanel.add(button1Panel);
        this.whatToCookButton = button1;

        JPanel button2Panel = new JPanel();
        button2Panel.setLayout(new BoxLayout(button2Panel, BoxLayout.Y_AXIS));
        JLabel imgButton2 = this.MakeImageLabel("casserole-dish-food-icon-classic.png");
        imgButton2.setAlignmentX(Component.CENTER_ALIGNMENT);
        button2Panel.add(imgButton2);
        JButton button2 = new JButton("Recetas");
        button2.setAlignmentX(Component.CENTER_ALIGNMENT);
        button2Panel.add(button2);
        buttonsPanel.add(button2Panel);
        this.recipesButton = button2;

        JPanel button3Panel = new JPanel();
        button3Panel.setLayout(new BoxLayout(button3Panel, BoxLayout.Y_AXIS));
        JLabel imgButton3 = this.MakeImageLabel("pho-food-icon-classic.png");
        imgButton3.setAlignmentX(Component.CENTER_ALIGNMENT);
        button3Panel.add(imgButton3);
        JButton button3 = new JButton("Alacena");
        button3.setAlignmentX(Component.CENTER_ALIGNMENT);
        button3Panel.add(button3);
        buttonsPanel.add(button3Panel);
        this.inventoryButton = button3;

        JPanel button4Panel = new JPanel();
        button4Panel.setLayout(new BoxLayout(button4Panel, BoxLayout.Y_AXIS));
        JLabel imgButton4 = this.MakeImageLabel("fork-food-icon-classic.png");
        imgButton4.setAlignmentX(Component.CENTER_ALIGNMENT);
        button4Panel.add(imgButton4);
        JButton button4 = new JButton("Utensilios");
        button4.setAlignmentX(Component.CENTER_ALIGNMENT);
        button4Panel.add(button4);
        buttonsPanel.add(button4Panel);
        this.utensilsButton = button4;

        this.root.add(buttonsPanel, BorderLayout.CENTER);
        this.ConnectButtonsActionEvents();
    }

    private void ConnectButtonsActionEvents(){
        this.whatToCookButton.addActionListener(e -> {
            Interfaz.getInstance().showPanel("QUE_COCINAR");
        });

        this.recipesButton.addActionListener(e -> {
            Interfaz.getInstance().showPanel("RECETAS");
        });

        this.utensilsButton.addActionListener(e -> {
            Interfaz.getInstance().showPanel("UTENSILS");
        });

        this.inventoryButton.addActionListener(e ->{
            Interfaz.getInstance().showPanel("INGREDIENTS");
        });
    }

    @Override
    public void onDisplay(){

    }
}
