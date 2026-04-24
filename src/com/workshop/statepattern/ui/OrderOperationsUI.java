package com.workshop.statepattern.ui;

import com.workshop.statepattern.context.OrderContext;
import com.workshop.statepattern.model.OrderItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

/**
 * OrderOperationsUI — Graphical User Interface for the State Pattern Workshop.
 *
 * Provides a visual representation of state changes and actions.
 * Intercepts System.out to display terminal logs in a rich text area.
 */
public class OrderOperationsUI extends JFrame {

    private final OrderContext order;
    
    private final JLabel[] stateLabels;
    private final JTextArea logArea;
    private final JPanel progressPanel;

    public OrderOperationsUI() {
        // Initialize an order
        List<OrderItem> items = List.of(
                new OrderItem("MacBook Pro", 1, 1999.99),
                new OrderItem("Magic Mouse", 1, 99.00)
        );
        this.order = new OrderContext("John Doe", items);

        // Configure Frame
        setTitle("Design Patterns Workshop: State Pattern in Action");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel)getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- TOP PANEL: Info and State Progress ---
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        
        JLabel titleLabel = new JLabel("Order: " + order.getOrderId() + " | Customer: " + order.getCustomerName());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        progressPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        String[] states = {"PENDING", "CONFIRMED", "SHIPPED", "DELIVERED"};
        stateLabels = new JLabel[states.length];
        
        for (int i = 0; i < states.length; i++) {
            stateLabels[i] = new JLabel(states[i]);
            stateLabels[i].setFont(new Font("Arial", Font.BOLD, 14));
            stateLabels[i].setForeground(Color.LIGHT_GRAY);
            progressPanel.add(stateLabels[i]);
            
            if (i < states.length - 1) {
                JLabel arrow = new JLabel(" ➔ ");
                arrow.setForeground(Color.GRAY);
                progressPanel.add(arrow);
            }
        }
        
        topPanel.add(progressPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER PANEL: Logs ---
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        logArea.setBackground(new Color(40, 44, 52));
        logArea.setForeground(new Color(171, 178, 191));
        
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("System Event Log"));
        add(scrollPane, BorderLayout.CENTER);

        // --- BOTTOM PANEL: Actions (Buttons) ---
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        
        JButton btnConfirm = new JButton("Confirm Order");
        JButton btnShip = new JButton("Ship Order");
        JButton btnDeliver = new JButton("Deliver Order");
        JButton btnCancel = new JButton("Cancel Order");

        // Styling buttons
        styleButton(btnConfirm, new Color(76, 175, 80));
        styleButton(btnShip, new Color(33, 150, 243));
        styleButton(btnDeliver, new Color(156, 39, 176));
        styleButton(btnCancel, new Color(244, 67, 54));

        buttonPanel.add(btnConfirm);
        buttonPanel.add(btnShip);
        buttonPanel.add(btnDeliver);
        buttonPanel.add(btnCancel);

        add(buttonPanel, BorderLayout.SOUTH);

        // --- Actions Logic ---
        btnConfirm.addActionListener(e -> {
            logArea.append("\n▶ User Action: Clicked 'Confirm'\n");
            order.confirm();
            updateUIState();
        });
        
        btnShip.addActionListener(e -> {
            logArea.append("\n▶ User Action: Clicked 'Ship'\n");
            order.ship();
            updateUIState();
        });
        
        btnDeliver.addActionListener(e -> {
            logArea.append("\n▶ User Action: Clicked 'Deliver'\n");
            order.deliver();
            updateUIState();
        });
        
        btnCancel.addActionListener(e -> {
            logArea.append("\n▶ User Action: Clicked 'Cancel'\n");
            order.cancel();
            updateUIState();
        });

        // Redirect System.out to the GUI Text Area
        redirectSystemOut();

        // Initial summary
        order.printSummary();
        updateUIState();
    }

    private void updateUIState() {
        String currentState = order.getCurrentState().getStateName();
        
        if (currentState.equals("CANCELLED")) {
            for (JLabel lbl : stateLabels) {
                lbl.setForeground(new Color(220, 53, 69)); // Bootstrap Red
            }
            return;
        }
        
        boolean passed = true;
        for (JLabel lbl : stateLabels) {
            String name = lbl.getText();
            
            if (passed) {
                lbl.setForeground(new Color(40, 167, 69)); // Green for completed
            } else {
                lbl.setForeground(Color.LIGHT_GRAY); // Gray for future
            }
            
            if (name.equals(currentState)) {
                passed = false;
                lbl.setForeground(new Color(0, 123, 255)); // Blue for current
                lbl.setFont(new Font("Arial", Font.BOLD, 18));
            } else {
                lbl.setFont(new Font("Arial", Font.BOLD, 14));
            }
        }
    }

    private void styleButton(JButton btn, Color color) {
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void redirectSystemOut() {
        PrintStream originalOut = System.out;
        PrintStream printStream = new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                // Ensure thread safety for Swing UI updates
                SwingUtilities.invokeLater(() -> {
                    logArea.append(String.valueOf((char) b));
                    logArea.setCaretPosition(logArea.getDocument().getLength());
                });
                originalOut.write(b); // Keep printing to console too
            }
        });
        System.setOut(printStream);
    }

    public static void main(String[] args) {
        // Run UI on the Event Dispatch Thread to follow Swing practices
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {}
            
            new OrderOperationsUI().setVisible(true);
        });
    }
}
