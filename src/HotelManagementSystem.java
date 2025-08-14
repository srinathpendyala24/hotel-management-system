import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class HotelManagementSystem {
    private JFrame frame;
    private JTabbedPane tabbedPane;
    private JTree roomTree;
    private JTree customerTree;
    private JTree bookingTree;
    private JTextField roomTypeField;
    private JTextField roomRateField;
    private JTextField availabilityField;
    private JTextField customerNameField;
    private JTextField customerPhoneField;
    private JTextField customerEmailField;
    private JTextField bookingCustomerIdField;
    private JTextField bookingRoomIdField;
    private JTextField checkInDateField;
    private JTextField checkOutDateField;

    public HotelManagementSystem() {
        frame = new JFrame();
        frame.setTitle("Hotel Management System");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        tabbedPane = new JTabbedPane();
        frame.add(tabbedPane);

        createRoomTab();
        createCustomerTab();
        createBookingTab();

        frame.setVisible(true);
    }

    private void createRoomTab() {
        JPanel roomPanel = new JPanel();
        roomPanel.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.setLayout(new GridLayout(3, 2, 10, 10));

        JLabel roomTypeLabel = new JLabel("Room Type");
        formPanel.add(roomTypeLabel);

        roomTypeField = new JTextField();
        formPanel.add(roomTypeField);

        JLabel roomRateLabel = new JLabel("Room Rate");
        formPanel.add(roomRateLabel);

        roomRateField = new JTextField();
        formPanel.add(roomRateField);

        JLabel availabilityLabel = new JLabel("Availability");
        formPanel.add(availabilityLabel);

        availabilityField = new JTextField();
        formPanel.add(availabilityField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addButton = new JButton("Add Room");
        addButton.setBackground(Color.GREEN);
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addRoom();
            }
        });
        buttonPanel.add(addButton);

        JButton deleteButton = new JButton("Delete Room");
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRoom();
            }
        });
        buttonPanel.add(deleteButton);

        roomPanel.add(formPanel, BorderLayout.NORTH);
        roomPanel.add(buttonPanel, BorderLayout.SOUTH);

        roomTree = new JTree();
        roomTree.setModel(new DefaultTreeModel(new DefaultMutableTreeNode("Rooms")));
        roomPanel.add(new JScrollPane(roomTree), BorderLayout.CENTER);

        tabbedPane.addTab("Rooms", roomPanel);
    }

    private void addRoom() {
        String roomType = roomTypeField.getText();
        double roomRate = Double.parseDouble(roomRateField.getText());
        String availability = availabilityField.getText();

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "root");
            Statement stmt = conn.createStatement();
            String sql = "INSERT INTO rooms (room_type, room_rate, availability) VALUES ('" + roomType + "', " + roomRate + ", '" + availability + "')";
            stmt.executeUpdate(sql);
            stmt.close();
            conn.close();

            JOptionPane.showMessageDialog(frame, "Room added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            updateRoomTree();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to add room", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRoom() {
        DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) roomTree.getLastSelectedPathComponent();
        if (selectedNode == null || selectedNode.isRoot()) {
            JOptionPane.showMessageDialog(frame, "Please select a room to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int roomId = Integer.parseInt(selectedNode.getUserObject().toString().split(":")[0].trim());

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "root");
            Statement stmt = conn.createStatement();
            String sql = "DELETE FROM rooms WHERE room_id = " + roomId;
            stmt.executeUpdate(sql);
            stmt.close();
            conn.close();

            JOptionPane.showMessageDialog(frame, "Room deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            updateRoomTree();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to delete room", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRoomTree() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Rooms");

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "root");
            Statement stmt = conn.createStatement();
            String sql = "SELECT * FROM rooms";
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                int roomId = rs.getInt("room_id");
                String roomType = rs.getString("room_type");
                double roomRate = rs.getDouble("room_rate");
                String availability = rs.getString("availability");

                DefaultMutableTreeNode roomNode = new DefaultMutableTreeNode(roomId + ": " + roomType + " - " + roomRate + " - " + availability);
                root.add(roomNode);
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        roomTree.setModel(new DefaultTreeModel(root));
    }

    private void createCustomerTab() {
        JPanel customerPanel = new JPanel();
        customerPanel.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.setLayout(new GridLayout(3, 2, 10, 10));

        JLabel customerNameLabel = new JLabel("Name");
        formPanel.add(customerNameLabel);

        customerNameField = new JTextField();
        formPanel.add(customerNameField);

        JLabel customerPhoneLabel = new JLabel("Phone");
        formPanel.add(customerPhoneLabel);

        customerPhoneField = new JTextField();
        formPanel.add(customerPhoneField);

        JLabel customerEmailLabel = new JLabel("Email");
        formPanel.add(customerEmailLabel);

        customerEmailField = new JTextField();
        formPanel.add(customerEmailField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addButton = new JButton("Add Customer");
        addButton.setBackground(Color.GREEN);
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCustomer();
            }
        });
        buttonPanel.add(addButton);

        JButton deleteButton = new JButton("Delete Customer");
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteCustomer();
            }
        });
        buttonPanel.add(deleteButton);

        customerPanel.add(formPanel, BorderLayout.NORTH);
        customerPanel.add(buttonPanel, BorderLayout.SOUTH);

        customerTree = new JTree();
        customerTree.setModel(new DefaultTreeModel(new DefaultMutableTreeNode("Customers")));
        customerPanel.add(new JScrollPane(customerTree), BorderLayout.CENTER);

        tabbedPane.addTab("Customers", customerPanel);
    }

    private void addCustomer() {
        String name = customerNameField.getText();
        String phone = customerPhoneField.getText();
        String email = customerEmailField.getText();

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "root");
            Statement stmt = conn.createStatement();
            String sql = "INSERT INTO customers (name, phone, email) VALUES ('" + name + "', '" + phone + "', '" + email + "')";
            stmt.executeUpdate(sql);
            stmt.close();
            conn.close();

            JOptionPane.showMessageDialog(frame, "Customer added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            updateCustomerTree();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to add customer", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCustomer() {
        DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) customerTree.getLastSelectedPathComponent();
        if (selectedNode == null || selectedNode.isRoot()) {
            JOptionPane.showMessageDialog(frame, "Please select a customer to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int customerId = Integer.parseInt(selectedNode.getUserObject().toString().split(":")[0].trim());

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "root");
            Statement stmt = conn.createStatement();
            String sql = "DELETE FROM customers WHERE customer_id = " + customerId;
            stmt.executeUpdate(sql);
            stmt.close();
            conn.close();

            JOptionPane.showMessageDialog(frame, "Customer deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            updateCustomerTree();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to delete customer", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCustomerTree() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Customers");

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "root");
            Statement stmt = conn.createStatement();
            String sql = "SELECT * FROM customers";
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                int customerId = rs.getInt("customer_id");
                String name = rs.getString("name");
                String phone = rs.getString("phone");
                String email = rs.getString("email");

                DefaultMutableTreeNode customerNode = new DefaultMutableTreeNode(customerId + ": " + name + " - " + phone + " - " + email);
                root.add(customerNode);
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        customerTree.setModel(new DefaultTreeModel(root));
    }

    private void createBookingTab() {
        JPanel bookingPanel = new JPanel();
        bookingPanel.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.setLayout(new GridLayout(4, 2, 10, 10));

        JLabel bookingCustomerIdLabel = new JLabel("Customer ID");
        formPanel.add(bookingCustomerIdLabel);

        bookingCustomerIdField = new JTextField();
        formPanel.add(bookingCustomerIdField);

        JLabel bookingRoomIdLabel = new JLabel("Room ID");
        formPanel.add(bookingRoomIdLabel);

        bookingRoomIdField = new JTextField();
        formPanel.add(bookingRoomIdField);

        JLabel checkInDateLabel = new JLabel("Check-in Date");
        formPanel.add(checkInDateLabel);

        checkInDateField = new JTextField();
        formPanel.add(checkInDateField);

        JLabel checkOutDateLabel = new JLabel("Check-out Date");
        formPanel.add(checkOutDateLabel);

        checkOutDateField = new JTextField();
        formPanel.add(checkOutDateField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addButton = new JButton("Add Booking");
        addButton.setBackground(Color.GREEN);
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addBooking();
            }
        });
        buttonPanel.add(addButton);

        JButton deleteButton = new JButton("Delete Booking");
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteBooking();
            }
        });
        buttonPanel.add(deleteButton);

        bookingPanel.add(formPanel, BorderLayout.NORTH);
        bookingPanel.add(buttonPanel, BorderLayout.SOUTH);

        bookingTree = new JTree();
        bookingTree.setModel(new DefaultTreeModel(new DefaultMutableTreeNode("Bookings")));
        bookingPanel.add(new JScrollPane(bookingTree), BorderLayout.CENTER);

        tabbedPane.addTab("Bookings", bookingPanel);
    }

    private void addBooking() {
        int customerId = Integer.parseInt(bookingCustomerIdField.getText());
        int roomId = Integer.parseInt(bookingRoomIdField.getText());
        String checkInDate = checkInDateField.getText();
        String checkOutDate = checkOutDateField.getText();

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "root");
            Statement stmt = conn.createStatement();
            String sql = "INSERT INTO bookings (customer_id, room_id, check_in_date, check_out_date) VALUES (" + customerId + ", " + roomId + ", '" + checkInDate + "', '" + checkOutDate + "')";
            stmt.executeUpdate(sql);
            stmt.close();
            conn.close();

            JOptionPane.showMessageDialog(frame, "Booking added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            updateBookingTree();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to add booking", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBooking() {
        DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) bookingTree.getLastSelectedPathComponent();
        if (selectedNode == null || selectedNode.isRoot()) {
            JOptionPane.showMessageDialog(frame, "Please select a booking to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int bookingId = Integer.parseInt(selectedNode.getUserObject().toString().split(":")[0].trim());

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "root");
            Statement stmt = conn.createStatement();
            String sql = "DELETE FROM bookings WHERE booking_id = " + bookingId;
            stmt.executeUpdate(sql);
            stmt.close();
            conn.close();

            JOptionPane.showMessageDialog(frame, "Booking deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
            updateBookingTree();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Failed to delete booking", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBookingTree() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Bookings");

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_management", "root", "root");
            Statement stmt = conn.createStatement();
            String sql = "SELECT * FROM bookings";
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                int bookingId = rs.getInt("booking_id");
                int customerId = rs.getInt("customer_id");
                int roomId = rs.getInt("room_id");
                String checkInDate = rs.getString("check_in_date");
                String checkOutDate = rs.getString("check_out_date");

                DefaultMutableTreeNode bookingNode = new DefaultMutableTreeNode(bookingId + ": Customer ID: " + customerId + " - Room ID: " + roomId + " - Check-in: " + checkInDate + " - Check-out: " + checkOutDate);
                root.add(bookingNode);
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        bookingTree.setModel(new DefaultTreeModel(root));
    }

    public static void main(String[] args) {
        new HotelManagementSystem();
    }
}
