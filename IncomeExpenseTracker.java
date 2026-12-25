import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;

public class IncomeExpenseTracker extends JFrame {
    private static final Path FILE = Paths.get("records.txt");

    private final JTextField incomeField = new JTextField();
    private final JTextField expenseField = new JTextField();
    private final JTextField categoryField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final JLabel balanceLabel = new JLabel("", SwingConstants.CENTER);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Type", "Amount", "Category", "Description"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public IncomeExpenseTracker() {
        super("Smart Income & Expense Tracker");

        JPanel form = new JPanel(new GridLayout(2, 4, 5, 5));
        form.add(new JLabel("Income (+):"));
        form.add(incomeField);
        form.add(new JLabel("Expense (-):"));
        form.add(expenseField);
        form.add(new JLabel("Category:"));
        form.add(categoryField);
        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        JButton addButton = new JButton("Add Record");
        JButton deleteButton = new JButton("Delete Selected");
        JButton saveButton = new JButton("Save");
        JButton loadButton = new JButton("Load");
        addButton.addActionListener(e -> addRecord());
        deleteButton.addActionListener(e -> deleteSelected());
        saveButton.addActionListener(e -> save());
        loadButton.addActionListener(e -> load());

        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(deleteButton);
        buttons.add(saveButton);
        buttons.add(loadButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(balanceLabel, BorderLayout.SOUTH);

        setLayout(new BorderLayout(5, 10));
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        updateBalance();
        setSize(700, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void addRecord() {
        String income = incomeField.getText().trim();
        String expense = expenseField.getText().trim();

        if (income.isEmpty() == expense.isEmpty()) {
            showMessage("Fill in either Income or Expense.");
            return;
        }

        try {
            String type = income.isEmpty() ? "Expense" : "Income";
            double amount = parseAmount(income.isEmpty() ? expense : income);
            model.addRow(new Object[] {type, amount, clean(categoryField), clean(descriptionField)});
        } catch (NumberFormatException e) {
            showMessage("Enter an amount greater than 0, using numbers only.");
            return;
        }

        incomeField.setText("");
        expenseField.setText("");
        categoryField.setText("");
        descriptionField.setText("");
        updateBalance();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMessage("Select a record first.");
            return;
        }
        model.removeRow(row);
        updateBalance();
    }

    // Each record is one line in records.txt, with tabs between the values.
    private void save() {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            lines.add(model.getValueAt(i, 0) + "\t" + model.getValueAt(i, 1) + "\t"
                    + model.getValueAt(i, 2) + "\t" + model.getValueAt(i, 3));
        }
        try {
            Files.write(FILE, lines, StandardCharsets.UTF_8);
            showMessage("Records saved.");
        } catch (IOException e) {
            showMessage("Could not save the records.");
        }
    }

    private void load() {
        if (!Files.exists(FILE)) {
            showMessage("No saved records yet.");
            return;
        }
        try {
            // Read everything first, so a damaged file does not wipe the table.
            List<Object[]> rows = new ArrayList<>();
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] parts = line.split("\t", -1);
                rows.add(new Object[] {parts[0], parseAmount(parts[1]), parts[2], parts[3]});
            }
            model.setRowCount(0);
            for (Object[] row : rows) {
                model.addRow(row);
            }
            updateBalance();
        } catch (IOException | RuntimeException e) {
            showMessage("Could not read the saved records.");
        }
    }

    private void updateBalance() {
        double income = 0;
        double expense = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            double amount = (double) model.getValueAt(i, 1);
            if (model.getValueAt(i, 0).equals("Income")) {
                income += amount;
            } else {
                expense += amount;
            }
        }
        balanceLabel.setText(String.format("Balance: \u20B9%.2f (Income: \u20B9%.2f | Expense: \u20B9%.2f)",
                income - expense, income, expense));
    }

    private static double parseAmount(String text) {
        double amount = Double.parseDouble(text);
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new NumberFormatException();
        }
        return amount;
    }

    private static String clean(JTextField field) {
        return field.getText().replace('\t', ' ').trim();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new IncomeExpenseTracker().setVisible(true));
    }
}
