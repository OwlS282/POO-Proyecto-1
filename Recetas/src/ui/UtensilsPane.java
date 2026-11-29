package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UtensilsPane extends BasePanel {
    private JButton addUtensilButton;
    private JButton removeUtensilButton;
    private JButton editUtensilButton;

    private JScrollPane utensilsScrollPane;
    private JTable utensilsTable;
    private DefaultTableModel utensilsTableModel;

    public UtensilsPane(LayoutManager rootLayout){
        super(rootLayout);
    }

    @Override
    protected void init(){
        JPanel sideBarPanel = new JPanel();

        sideBarPanel.setLayout(new BoxLayout(sideBarPanel, BoxLayout.Y_AXIS));
        sideBarPanel.add(this.MakeGoHomeButton());

        this.addUtensilButton = this.MakeButtonWithIcon("add-button.png");
        sideBarPanel.add(this.addUtensilButton);

        this.removeUtensilButton = this.MakeButtonWithIcon("trash-icon.png");
        sideBarPanel.add(this.removeUtensilButton);

        this.editUtensilButton = this.MakeButtonWithIcon("pencil-icon.png");
        sideBarPanel.add(this.editUtensilButton);
        this.root.add(sideBarPanel, BorderLayout.WEST);

        this.utensilsTableModel = new NecesariosTableModel("Utensilios");
        this.utensilsTable = new JTable(this.utensilsTableModel);
        this.utensilsTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        this.utensilsScrollPane = new JScrollPane(this.utensilsTable);
        this.root.add(this.utensilsScrollPane, BorderLayout.CENTER);
    }

    private void ConnectButtonsActionEvents(){
        this.addUtensilButton.addActionListener(e -> {

        });

        this.removeUtensilButton.addActionListener(e -> {

        });

        this.editUtensilButton.addActionListener(e -> {

        });
    }
}
