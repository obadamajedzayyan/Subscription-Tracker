import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Locale;

public class SubscriptionGUI extends JFrame {
    // One list holds all three child types (polymorphism)
    private final ArrayList<Subscription> subscriptions = new ArrayList<>();
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> list = new JList<>(listModel);

    private final JTextField nameField = new JTextField(10);
    private final JTextField priceField = new JTextField(6);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Individual", "Shared", "Annual"});
    private final JLabel extraLabel = new JLabel("Extra:");
    private final JTextField extraField = new JTextField(6);
    private final JLabel totalLabel = new JLabel("Monthly: 0.00 | Savings: 0.00 | Yearly: 0.00", SwingConstants.CENTER);

    private double totalFull, totalMonthly, totalSavings, totalYearly; // filled by updateTotal()

    public SubscriptionGUI() {
        super("Subscription Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel top = new JPanel(new FlowLayout());
        top.add(new JLabel("Name:"));  top.add(nameField);
        top.add(new JLabel("Price:")); top.add(priceField);
        top.add(new JLabel("Type:"));  top.add(typeBox);
        top.add(extraLabel);           top.add(extraField);
        JButton addBtn = new JButton("Add");
        JButton calcBtn = new JButton("Calculate");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(addBtn); buttons.add(calcBtn); buttons.add(deleteBtn); buttons.add(clearBtn);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(totalLabel, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(list), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        // Connect each control to its method
        typeBox.addActionListener(e -> updateExtraField());
        addBtn.addActionListener(e -> addSubscription());
        calcBtn.addActionListener(e -> showTotal());
        deleteBtn.addActionListener(e -> deleteSelected());
        clearBtn.addActionListener(e -> clearAll());
        updateExtraField();
    }

    private void updateExtraField() {
        extraField.setText("");
        String type = (String) typeBox.getSelectedItem();
        if (type.equals("Shared")) {
            extraLabel.setText("People:");
            extraField.setEnabled(true);
        } else if (type.equals("Annual")) {
            extraLabel.setText("Discount %:");
            extraField.setEnabled(true);
        } else {
            extraLabel.setText("Extra:");
            extraField.setEnabled(false);
        }
    }

    private void addSubscription() {
        try {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText().trim());
            String type = (String) typeBox.getSelectedItem();
            Subscription sub; // parent type, child object
            if (type.equals("Shared")) {
                sub = new SharedSubscription(name, price, Integer.parseInt(extraField.getText().trim()));
            } else if (type.equals("Annual")) {
                sub = new AnnualSubscription(name, price, Double.parseDouble(extraField.getText().trim()));
            } else {
                sub = new IndividualSubscription(name, price);
            }
            subscriptions.add(sub);
            listModel.addElement(sub.toString());
            updateTotal();
            nameField.setText(""); priceField.setText(""); extraField.setText("");
        } catch (NumberFormatException ex) { // must come BEFORE IllegalArgumentException (it is a child of it)
            JOptionPane.showMessageDialog(this, "Please enter valid numbers.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showTotal() {
        updateTotal();
        if (subscriptions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No subscriptions yet. Add one first.");
            return;
        }
        String msg = String.format(Locale.US,
                "Subscriptions: %d\nFull monthly price: %.2f\nYour monthly cost: %.2f\n"
                + "Monthly savings: %.2f\nYearly cost: %.2f\nYearly savings: %.2f",
                subscriptions.size(), totalFull, totalMonthly, totalSavings, totalYearly, totalSavings * 12.0);
        JOptionPane.showMessageDialog(this, msg, "Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelected() {
        int index = list.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Please select a subscription first.");
            return;
        }
        subscriptions.remove(index);
        listModel.remove(index);
        updateTotal();
    }

    private void clearAll() {
        subscriptions.clear();
        listModel.clear();
        updateTotal();
    }

    private void updateTotal() {
        totalFull = 0; totalMonthly = 0; totalSavings = 0; totalYearly = 0;
        for (Subscription s : subscriptions) { // same calls, different behavior per child (polymorphism)
            totalFull += s.getPrice();
            totalMonthly += s.getMonthlyCost();
            totalSavings += s.getMonthlySavings();
            totalYearly += s.getAnnualCost();
        }
        totalLabel.setText(String.format(Locale.US, "Monthly: %.2f | Savings: %.2f | Yearly: %.2f",
                totalMonthly, totalSavings, totalYearly));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SubscriptionGUI().setVisible(true));
    }
}
