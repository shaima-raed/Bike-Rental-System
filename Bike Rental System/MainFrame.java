package project.bikerental;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {
    
    private RentalService service;
    private User currentUser;
    private JLabel membershipLabel;
    private JLabel statusLabel;
    private JPanel bikesPanel;
    private DataStore store;
    private JLabel activeRentalLabel;
    private JLabel userNameLabel;

    public MainFrame() {
        super("Bike Rental System");
        this.service = new RentalService();
        this.store = DataStore.getInstance();
        
        userNameLabel = new JLabel("User: ");
        membershipLabel = new JLabel("Type: ");
        activeRentalLabel = new JLabel("Active: None");
        statusLabel = new JLabel("Status: Ready"); 
        
        Font f = new Font("Arial", Font.BOLD, 14);
        userNameLabel.setFont(f); 
        membershipLabel.setFont(f); 
        activeRentalLabel.setFont(f);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        setLayout(new BorderLayout());
        add(buildUserInfoPanel(), BorderLayout.NORTH);
        add(buildScrollArea(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        showLoginDialog();
    }

    public void updateUserInfoLabels() {
        if (currentUser != null) {
            userNameLabel.setText("User: " + currentUser.getName());
            membershipLabel.setText("Type: " + (currentUser.isMembershipActive() ? "Member" : "Visitor"));
            activeRentalLabel.setText("Active: " + (currentUser.hasActiveRental() ? currentUser.getActiveRentalId() : "None"));
        }
    }

    public void onRentBike() {
        if (currentUser == null) {
            showError("Please login first.");
            return;
        }
        if (currentUser.hasActiveRental()) {
            showError("You already have an active rental!");
            return;
        }
        
        String bikeId = JOptionPane.showInputDialog(this, "Enter Bike ID to rent:");
        if (bikeId == null || bikeId.trim().isEmpty()) return;
        
        String hoursStr = JOptionPane.showInputDialog(this, "How many hours?");
        if (hoursStr != null && !hoursStr.isEmpty()) {
            try {
                int hours = Integer.parseInt(hoursStr);
                String result = service.rentBike(currentUser.getUserId(), bikeId, hours);
                
                if (result.startsWith("Error")) {
                    showError(result);
                } else {
                    showInfo("Rent Bike", result);
                    setStatus("Successfully rented bike: " + bikeId);
                    updateUserInfoLabels();
                    refreshBikes(null);
                }
            } catch (NumberFormatException ex) {
                showError("Please enter a valid number for hours!");
            }
        }
    }

    public String typeIcon(BikeType type) {
        if (type == null) return "🚲";
        switch (type) {
            case MOUNTAIN: return "🚵";
            case ELECTRIC: return "⚡";
            case REGULAR: return "🚲";
            default: return "🚲";
        }
    }

    public Color typeColor(BikeType type) {
        if (type == null) return Color.WHITE;
        switch (type) {
            case MOUNTAIN: return new Color(255, 235, 205); 
            case ELECTRIC: return new Color(224, 255, 255);
            case REGULAR: return new Color(245, 255, 250); 
            default: return Color.WHITE;
        }
    }

    public void showLoginDialog() {
        Object[] users = store.getUsers().toArray();
        if (users.length == 0) return;

        User selected = (User) JOptionPane.showInputDialog(this, "Select User:", "Login", 
                JOptionPane.QUESTION_MESSAGE, null, users, users[0]);
        
        if (selected != null) {
            currentUser = selected;
            setStatus("Logged in as " + currentUser.getName());
            updateUserInfoLabels();
            refreshBikes(null);
        } else {
            System.exit(0);
        }
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void onReturnBike() {
        if (currentUser != null && currentUser.hasActiveRental()) {
            String receipt = service.returnBike(currentUser.getActiveRentalId());
            if (receipt.startsWith("Error")) {
                showError(receipt);
            } else {
                showInfo("Return Receipt", receipt);
                setStatus("Bike returned successfully.");
                updateUserInfoLabels();
                refreshBikes(null);
            }
        } else {
            showError("No active rental to return!");
        }
    }

    public void refreshBikes(BikeType type) {
        bikesPanel.removeAll();
        for (Bike b : store.getBikes()) {
            if (type == null || b.getType() == type) {
                bikesPanel.add(buildBikeCard(b));
            }
        }
        bikesPanel.revalidate();
        bikesPanel.repaint();
    }

    public JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel actPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton rentBtn = new JButton("Rent By ID");
        rentBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onRentBike();
            }
        });
        
        JButton retBtn = new JButton("Return Bike");
        retBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onReturnBike();
            }
        });
        
        JButton myRentalsBtn = new JButton("My Rentals");
        myRentalsBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showMyRentals();
            }
        });

        actPanel.add(rentBtn);
        actPanel.add(retBtn);
        actPanel.add(myRentalsBtn);

        panel.add(buildFilterButtons(), BorderLayout.WEST);
        panel.add(actPanel, BorderLayout.EAST);
        panel.add(statusLabel, BorderLayout.SOUTH);
        
        return panel;
    }

    public JPanel buildUserInfoPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        panel.setBackground(new Color(230, 230, 250)); 
        
        JButton switchUserBtn = new JButton("Switch User");
        switchUserBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showLoginDialog();
            }
        });
        
        panel.add(switchUserBtn);
        panel.add(userNameLabel); 
        panel.add(membershipLabel); 
        panel.add(activeRentalLabel);
        
        return panel;
    }

    public JPanel buildBikeCard(final Bike bike) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        card.setBackground(typeColor(bike.getType()));
        
        JPanel infoPanel = new JPanel(new GridLayout(4, 1));
        infoPanel.setOpaque(false); 
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel nameLabel = new JLabel(typeIcon(bike.getType()) + " " + bike.getType() + " (" + bike.getBikeId() + ")");
        nameLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        JLabel rateLabel = new JLabel("Rate: $" + bike.getHourlyRate() + " / hr");
        JLabel extraLabel = new JLabel(" "); 
        JLabel statusLbl = new JLabel(bike.isAvailable() ? "Status: Available" : "Status: Rented");
        statusLbl.setForeground(bike.isAvailable() ? new Color(0, 128, 0) : Color.BLUE);
        
        if (bike.getType() == BikeType.ELECTRIC) {
            extraLabel.setText("Battery: " + bike.getBatteryLevel() + "%");
            if (bike.getBatteryLevel() < 100) {
                extraLabel.setForeground(Color.RED);
            }
        } else if (bike.getType() == BikeType.MOUNTAIN) {
            extraLabel.setText("Requires age 18+");
        }
        
        infoPanel.add(nameLabel);
        infoPanel.add(rateLabel);
        infoPanel.add(extraLabel);
        infoPanel.add(statusLbl);
        card.add(infoPanel, BorderLayout.CENTER);
        
        JPanel buttonsPanel = new JPanel(new GridLayout(1, 0, 5, 0));
        buttonsPanel.setOpaque(false);

        JButton rentBtn = new JButton(bike.isAvailable() ? "Rent This Bike" : "Rented");
        rentBtn.setEnabled(bike.isAvailable());
        rentBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentUser == null) {
                    showError("Please login first.");
                    return;
                }
                if (currentUser.hasActiveRental()) {
                    showError("You already have an active rental!");
                    return;
                }
                String input = JOptionPane.showInputDialog(MainFrame.this, "How many hours?");
                if (input != null && !input.isEmpty()) {
                    try {
                        int hours = Integer.parseInt(input);
                        String result = service.rentBike(currentUser.getUserId(), bike.getBikeId(), hours);
                        
                        if (result.startsWith("Error")) {
                            showError(result); 
                        } else {
                            showInfo("Success", result);
                            setStatus("Rented " + bike.getBikeId());
                            updateUserInfoLabels();
                            refreshBikes(null);
                        }
                    } catch (NumberFormatException ex) {
                        showError("Please enter a valid number!");
                    }
                }
            }
        });

        if (bike.getType() == BikeType.ELECTRIC && bike.getBatteryLevel() < 100) {
            JButton chargeBtn = new JButton("Recharge ⚡");
            chargeBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String res = service.rechargeBike(bike.getBikeId());
                    showInfo("Recharge", res);
                    refreshBikes(null);
                }
            });
            buttonsPanel.add(chargeBtn);
        }

        buttonsPanel.add(rentBtn);
        card.add(buttonsPanel, BorderLayout.SOUTH);
        
        return card;
    }

    public JScrollPane buildScrollArea() {
        bikesPanel = new JPanel(new GridLayout(0, 3, 20, 20));
        bikesPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JScrollPane scroll = new JScrollPane(bikesPanel);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        return scroll;
    }

    public void setStatus(String msg) {
        statusLabel.setText("Status: " + msg);
    }

    public void showMyRentals() {
        if (currentUser == null) {
            showError("Please login to view your rentals.");
            return;
        }

        StringBuilder history = new StringBuilder("Rental History for " + currentUser.getName() + ":\n\n");
        boolean found = false;
        
        for (Rental r : store.getRentals()) {
            if (r.getUserId().equals(currentUser.getUserId())) {
                history.append("- Bike: ").append(r.getBikeId())
                       .append(" | Hours: ").append(r.getAgreedHours())
                       .append(" | Cost: $").append(r.getTotalCost())
                       .append(r.isCompleted() ? " [Completed]" : " [Active]")
                       .append("\n");
                found = true;
            }
        }
        
        if (!found) {
            showInfo("My Rentals", "No rental history found.");
        } else {
            showInfo("My Rentals", history.toString());
        }
    }

    public JPanel buildFilterButtons() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter: "));
        
        JButton btnAll = new JButton("All");
        btnAll.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshBikes(null);
            }
        });
        filterPanel.add(btnAll);

        for (final BikeType type : BikeType.values()) {
            JButton btn = new JButton(type.name());
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    refreshBikes(type);
                }
            });
            filterPanel.add(btn);
        }
        return filterPanel;
    }

    public void showInfo(String title, String msg) {
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame().setVisible(true);
            }
        });
    }
}