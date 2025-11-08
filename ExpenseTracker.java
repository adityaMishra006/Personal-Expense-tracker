import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ExpenseTracker extends JFrame {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/expense_tracker";
    private static final String DB_USER = "root"; // your MySQL username
    private static final String DB_PASS = "wingardiumleviosa"; // your MySQL password

    private JTextField categoryField, amountField, dateField, descField;
    private JTable table;
    private DefaultTableModel model;
    private JLabel totalLabel;

    public ExpenseTracker() {
        setTitle("Personal Expense Tracker");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Expense"));

        inputPanel.add(new JLabel("Category:"));
        categoryField = new JTextField();
        inputPanel.add(categoryField);

        inputPanel.add(new JLabel("Amount:"));
        amountField = new JTextField();
        inputPanel.add(amountField);

        inputPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        dateField = new JTextField(LocalDate.now().toString());
        inputPanel.add(dateField);

        inputPanel.add(new JLabel("Description:"));
        descField = new JTextField();
        inputPanel.add(descField);

        JButton addBtn = new JButton("Add Expense");
        inputPanel.add(addBtn);

        JButton deleteBtn = new JButton("Delete Selected");
        inputPanel.add(deleteBtn);

        add(inputPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Category", "Amount", "Date", "Description"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel = new JLabel("Total: ₹0.00");
        JButton refreshBtn = new JButton("Refresh");
        bottomPanel.add(refreshBtn);
        bottomPanel.add(totalLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addExpense());
        deleteBtn.addActionListener(e -> deleteExpense());
        refreshBtn.addActionListener(e -> loadExpenses());

        loadExpenses();
        setVisible(true);
    }

    private void addExpense() {
        String category = categoryField.getText();
        String amountText = amountField.getText();
        String date = dateField.getText();
        String desc = descField.getText();

        if (category.isEmpty() || amountText.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            double amount = Double.parseDouble(amountText);
            String query = "INSERT INTO expenses (category, amount, date, description) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, category);
            pst.setDouble(2, amount);
            pst.setString(3, date);
            pst.setString(4, desc);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Expense Added!");
            loadExpenses();
            clearFields();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteExpense() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to delete");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(selectedRow, 0).toString());

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String query = "DELETE FROM expenses WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Expense Deleted!");
            loadExpenses();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadExpenses() {
        model.setRowCount(0);
        double total = 0.0;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM expenses ORDER BY date DESC");

            while (rs.next()) {
                int id = rs.getInt("id");
                String category = rs.getString("category");
                double amount = rs.getDouble("amount");
                String date = rs.getString("date");
                String desc = rs.getString("description");

                total += amount;
                model.addRow(new Object[]{id, category, amount, date, desc});
            }
            totalLabel.setText("Total: ₹" + String.format("%.2f", total));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void clearFields() {
        categoryField.setText("");
        amountField.setText("");
        descField.setText("");
        dateField.setText(LocalDate.now().toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ExpenseTracker::new);
    }
}
