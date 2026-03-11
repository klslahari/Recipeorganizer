import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;

class CustomException extends Exception {
    CustomException(String s) { super(s); }
}

class Recipe implements Comparable<Recipe> {
    String name;
    String category;
    String ingredients;
    String instructions;

    Recipe(String n, String c, String ing, String ins) {
        name = n;
        category = c;
        ingredients = ing;
        instructions = ins;
    }

    public int compareTo(Recipe r) {
        return this.name.toLowerCase().compareTo(r.name.toLowerCase());
    }

    public String toString() {
        String str = "";
        str = "Name: " + name + "\n";
        str += "Category: " + category + "\n";
        str += "Ingredients:\n" + ingredients + "\n";
        str += "Instructions:\n" + instructions + "\n";
        return str;
    }
}

class RecipeManager {
    TreeSet<Recipe> recipes;

    RecipeManager() {
        recipes = new TreeSet<Recipe>();
    }

    void addRecipe(Recipe r) throws CustomException {
        if (r.name.trim().isEmpty()) {
            throw new CustomException("Name required");
        }
        for (Recipe x : recipes) {
            if (x.name.equalsIgnoreCase(r.name)) {
                throw new CustomException("Duplicate name");
            }
        }
        recipes.add(r);
    }

    String showRecipes() {
        StringBuilder sb = new StringBuilder();
        for (Recipe r : recipes) {
            sb.append(r.toString());
            sb.append("\n---\n");
        }
        if (sb.length() == 0) {
            return "No recipes to show.";
        } else {
            return sb.toString();
        }
    }

    void editRecipe(String oldName, Recipe updated) throws CustomException {
        Recipe target = null;
        for (Recipe r : recipes) {
            if (r.name.equalsIgnoreCase(oldName)) {
                target = r;
                break;
            }
        }
        if (target != null) {
            recipes.remove(target);
            recipes.add(updated);
        } else {
            throw new CustomException("Recipe not found for update.");
        }
    }

    void saveRecipes(String file) throws CustomException {
        try {
            PrintWriter out = new PrintWriter(file);
            for (Recipe r : recipes) {
                out.println("---");
                out.println(r.name);
                out.println(r.category);
                out.println(r.ingredients.replace("\n","\\n"));
                out.println(r.instructions.replace("\n","\\n"));
            }
            out.close();
        } catch(Exception e) {
            throw new CustomException("Save failed: " + e.getMessage());
        }
    }

    void loadRecipes(String file) throws CustomException {
        try {
            recipes.clear();
            BufferedReader in = new BufferedReader(new FileReader(file));
            String line;
            while ((line = in.readLine()) != null) {
                if (line.equals("---")) {
                    String n = in.readLine();
                    String c = in.readLine();
                    String ing = in.readLine().replace("\\n","\n");
                    String ins = in.readLine().replace("\\n","\n");
                    recipes.add(new Recipe(n, c, ing, ins));
                }
            }
            in.close();
        } catch(Exception e) {
            throw new CustomException("Load failed: " + e.getMessage());
        }
    }

    String[][] getTableRows() {
        int size = recipes.size();
        String[][] arr = new String[size][2];
        int idx = 0;
        for (Recipe r : recipes) {
            arr[idx][0] = r.name;
            arr[idx][1] = r.category;
            idx++;
        }
        return arr;
    }

    Recipe getRecipeByName(String name) {
        for (Recipe r : recipes) {
            if (r.name.equalsIgnoreCase(name)) {
                return r;
            }
        }
        return null;
    }
}

class Banner extends Thread {
    JLabel label;
    String msg;

    Banner(JLabel l) {
        label = l;
        msg = l.getText() + "      ";
    }

    public void run() {
        String sc = msg;
        label.setHorizontalAlignment(SwingConstants.CENTER);
        while(true) {
            label.setText(sc);
            sc = sc.substring(1) + sc.charAt(0);
            try {
                Thread.sleep(130);
            } catch(Exception e) {
            }
        }
    }
}

class RecipeOrganiser extends JFrame implements ActionListener, FocusListener {
    JLabel bannerLabel;
    JLabel nameLabel;
    JLabel catLabel;
    JLabel ingLabel;
    JLabel insLabel;

    JTextField nameField;
    JComboBox<String> catCombo;
    JTextArea ingArea;
    JTextArea insArea;
    JTextArea outArea;

    JTable table;
    DefaultTableModel tblModel;

    JButton addBtn;
    JButton showBtn;
    JButton editBtn;
    JMenuItem saveMenu;
    JMenuItem loadMenu;
    JMenuItem exitMenu;

    RecipeManager manager;
    String editOriginalName = null;

    RecipeOrganiser() {
        setTitle("Recipe Organizer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800,600);

        manager = new RecipeManager();

        bannerLabel = new JLabel("Recipe Organizer");
        bannerLabel.setFont(new Font("Segoe UI", Font.BOLD, 27));
        bannerLabel.setOpaque(true);
        bannerLabel.setBackground(new Color(255,237,217));
        bannerLabel.setForeground(new Color(90,40,150));
        bannerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(bannerLabel, BorderLayout.NORTH);
        Banner bannerThread = new Banner(bannerLabel);
        bannerThread.start();

        JPanel inputPanel = new JPanel(new GridLayout(5,2,10,10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(15,15,5,15));

        nameLabel = new JLabel("Recipe Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        nameField = new JTextField("Enter name");
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        nameField.addFocusListener(this);

        catLabel = new JLabel("Category:");
        catLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        catCombo = new JComboBox<String>(new String[]{"Breakfast", "Lunch", "Snacks", "Desserts"});
        catCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        ingLabel = new JLabel("Ingredients:");
        ingLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        ingArea = new JTextArea("Enter ingredients",2,22);
        ingArea.setFont(new Font("Consolas", Font.PLAIN, 15));
        ingArea.setLineWrap(true);
        ingArea.addFocusListener(this);
        JScrollPane ingScroll = new JScrollPane(ingArea);

        insLabel = new JLabel("Instructions:");
        insLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        insArea = new JTextArea("Enter instructions",3,22);
        insArea.setFont(new Font("Consolas", Font.PLAIN, 15));
        insArea.setLineWrap(true);
        insArea.addFocusListener(this);
        JScrollPane insScroll = new JScrollPane(insArea);

        addBtn = new JButton("Add Recipe");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        addBtn.addActionListener(this);

        showBtn = new JButton("Show All Recipes");
        showBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        showBtn.addActionListener(this);

        editBtn = new JButton("Edit Recipe");
        editBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        editBtn.addActionListener(this);

        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(catLabel);
        inputPanel.add(catCombo);
        inputPanel.add(ingLabel);
        inputPanel.add(ingScroll);
        inputPanel.add(insLabel);
        inputPanel.add(insScroll);
        inputPanel.add(addBtn);
        inputPanel.add(showBtn);

        
        tblModel = new DefaultTableModel(new String[]{"Name","Category"}, 0) {
            public boolean isCellEditable(int r, int c){ return false; }
        };

        table = new JTable(tblModel);
        table.setRowHeight(22);
        table.setFont(new Font("Segoe UI",Font.PLAIN,14));
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,15));
        JScrollPane tblScroll = new JScrollPane(table);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("All Recipes (Name / Category)"));
        tablePanel.add(tblScroll, BorderLayout.CENTER);

        
        outArea = new JTextArea(6, 60);
        outArea.setEditable(false);
        outArea.setBackground(new Color(238,250,238));
        outArea.setFont(new Font("Consolas",Font.BOLD,14));
        JScrollPane outScroll = new JScrollPane(outArea);

        JPanel editPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        editPanel.add(editBtn);

        
        JPanel centerGroup = new JPanel(new BorderLayout(10,13));
        centerGroup.setBorder(BorderFactory.createEmptyBorder(10,15,15,15));
        centerGroup.add(inputPanel, BorderLayout.NORTH);
        centerGroup.add(tablePanel, BorderLayout.CENTER);
        centerGroup.add(editPanel, BorderLayout.WEST);
        centerGroup.add(outScroll, BorderLayout.SOUTH);

        add(centerGroup);

        
        JMenuBar mb = new JMenuBar();
        JMenu mFile = new JMenu("File");

        saveMenu = new JMenuItem("Save to .txt");
        saveMenu.addActionListener(this);

        loadMenu = new JMenuItem("Load from .txt");
        loadMenu.addActionListener(this);

        exitMenu = new JMenuItem("Exit");
        exitMenu.addActionListener(this);

        mFile.add(saveMenu);
        mFile.add(loadMenu);
        mFile.add(exitMenu);
        mb.add(mFile);
        setJMenuBar(mb);

        setVisible(true);
        updateTable();

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int idx = table.getSelectedRow();
                if (idx >= 0) {
                    String rname = (String)tblModel.getValueAt(idx, 0);
                    Recipe r = manager.getRecipeByName(rname);
                    if (r != null) {
                        nameField.setText(r.name);
                        catCombo.setSelectedItem(r.category);
                        ingArea.setText(r.ingredients);
                        insArea.setText(r.instructions);
                        editOriginalName = r.name;
                    }
                }
            }
        });
    }

    public void focusGained(FocusEvent f) {
         if(f.getSource() == nameField) {
            nameField.setText("");
        }
        if(f.getSource() == ingArea) {
            ingArea.setText("");
        }
        if(f.getSource() == insArea) {
            insArea.setText("");
        }
    }

    public void focusLost(FocusEvent f) {}

    public void actionPerformed(ActionEvent ae) {
        Object src = ae.getSource();
        String file = "recipes.txt";
        try {
            if(src == addBtn) {
                handleAddRecipe();
            }
            else if(src == showBtn) {
                handleShowRecipes();
            }
            else if(src == editBtn) {
                handleEditRecipe();
            }
            else if(src == saveMenu) {
                handleSaveRecipes(file);
            }
            else if(src == loadMenu) {
                handleLoadRecipes(file);
            }
            else if(src == exitMenu) {
                dispose();
            }
        } catch(CustomException ce) {
            JOptionPane.showMessageDialog(this, ce.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    void handleAddRecipe() throws CustomException {
        String n = nameField.getText();
        String c = (String)catCombo.getSelectedItem();
        String ing = ingArea.getText();
        String ins = insArea.getText();

        if(n.trim().isEmpty() || c == null || ing.trim().isEmpty() || ins.trim().isEmpty()) {
            throw new CustomException("No field can be empty!");
        }

        Recipe r = new Recipe(n, c, ing, ins);
        manager.addRecipe(r);
        updateTable();
        outArea.setText("Recipe added!");
    }

    void handleShowRecipes() {
        outArea.setText(manager.showRecipes());
    }

    void handleEditRecipe() throws CustomException {
        if(editOriginalName != null) {
            String n = nameField.getText();
            String c = (String)catCombo.getSelectedItem();
            String ing = ingArea.getText();
            String ins = insArea.getText();

            if(n.trim().isEmpty() || c == null || ing.trim().isEmpty() || ins.trim().isEmpty()) {
                throw new CustomException("No field can be empty!");
            }

            Recipe updated = new Recipe(n, c, ing, ins);
            manager.editRecipe(editOriginalName, updated);
            updateTable();
            outArea.setText("Edited recipe \"" + n + "\" successfully!");
            editOriginalName = null;
        } else {
            outArea.setText("Select a recipe from the table to edit.");
        }
    }

    void handleSaveRecipes(String file) throws CustomException {
        manager.saveRecipes(file);
        outArea.setText("Saved to " + file);
    }

    void handleLoadRecipes(String file) throws CustomException {
        manager.loadRecipes(file);
        updateTable();
        outArea.setText("Loaded from " + file + "\n" + manager.showRecipes());
    }

    void updateTable() {
        String[][] data = manager.getTableRows();
        tblModel.setRowCount(0);
        for(int i=0; i<data.length; i++) {
            String[] row = data[i];
            tblModel.addRow(row);
        }
    }

    public static void main(String args[]) {
        new RecipeOrganiser();
    }
}
