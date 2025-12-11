import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Data models
class Room {
    int number; boolean occupied;
    Room(int number){ this.number = number; this.occupied = false; }
}
class Tenant {
    String username, password, contact, email; int roomNumber;
    Tenant(String u, String p, int r, String c, String e){
        username = u; password = p; roomNumber = r; contact = c; email = e;
    }
}
class Payment {
    String tenantUsername; double amount; boolean paid;
    Payment(String u, double a){ tenantUsername = u; amount = a; paid = false; }
}
class Feedback {
    String tenantUsername, message;
    Feedback(String u, String m){ tenantUsername = u; message = m; }
}

public class BoardingHouseSystem {

    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Tenant> tenants = new ArrayList<>();
    static ArrayList<Payment> payments = new ArrayList<>();
    static ArrayList<Feedback> feedbacks = new ArrayList<>();

    public static void main(String[] args) {
        rooms.clear();
        for (int i = 1; i <= 50; i++) rooms.add(new Room(i));

        tenants.clear();
        tenants.add(new Tenant("Juan", "1234", 1, "09123456789", "juan@gmail.com"));

        for (Tenant t : tenants) {
            for (Room r : rooms) if (r.number == t.roomNumber) {
                r.occupied = true;
                break;
            }
        }

        JFrame loginFrame = new JFrame("Boarding House Login");
        loginFrame.setSize(450, 400);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel title = new JLabel("Boarding House System");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        loginFrame.add(title, gbc);

        gbc.gridwidth = 1;
        loginFrame.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        loginFrame.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        loginFrame.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        loginFrame.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton loginBtn = new JButton("Login");
        loginFrame.add(loginBtn, gbc);

        gbc.gridy = 4;
        JButton createBtn = new JButton("Create Tenant Account");
        loginFrame.add(createBtn, gbc);

        gbc.gridy = 5;
        JButton forgotPassBtn = new JButton("Forgot Password");
        loginFrame.add(forgotPassBtn, gbc);

        gbc.gridy = 6;
        JButton forgotContactBtn = new JButton("Forgot / Update Contact");
        loginFrame.add(forgotContactBtn, gbc);

        gbc.gridy = 7;
        JButton exitBtn = new JButton("Exit");
        loginFrame.add(exitBtn, gbc);

        loginBtn.addActionListener(e -> {
            String user = usernameField.getText();
            String pass = new String(passwordField.getPassword());

            if ("admin".equals(user) && "123".equals(pass)) {
                loginFrame.dispose();
                openAdminDashboard();
            } else {
                boolean found = false;
                for (Tenant t : tenants) {
                    if (t.username.equals(user) && t.password.equals(pass)) {
                        loginFrame.dispose();
                        openTenantDashboard(t);
                        found = true;
                        break;
                    }
                }
                if(!found) JOptionPane.showMessageDialog(loginFrame, "Invalid credentials!");
            }
        });

        createBtn.addActionListener(e -> createTenantAccount(loginFrame));
        forgotPassBtn.addActionListener(e -> forgotPassword(loginFrame));
        forgotContactBtn.addActionListener(e -> forgotContact(loginFrame));
        exitBtn.addActionListener(e -> System.exit(0));

        loginFrame.setVisible(true);
    }

    static void createTenantAccount(JFrame parent){
        JTextField nameField = new JTextField();
        JTextField contactField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passField = new JPasswordField();

        ArrayList<Integer> availableRooms = new ArrayList<>();
        for(Room r : rooms) if(!r.occupied) availableRooms.add(r.number);
        if(availableRooms.isEmpty()){
            JOptionPane.showMessageDialog(parent, "No vacant rooms available!");
            return;
        }
        JComboBox<Integer> roomSelect = new JComboBox<>(availableRooms.toArray(new Integer[0]));
        JTextField initialPayment = new JTextField();

        Object[] msg = {
                "Full Name:", nameField,
                "Contact Number:", contactField,
                "Gmail:", emailField,
                "Password:", passField,
                "Select Room:", roomSelect,
                "Initial Payment:", initialPayment
        };

        int res = JOptionPane.showConfirmDialog(parent, msg, "Create Tenant Account", JOptionPane.OK_CANCEL_OPTION);
        if(res==JOptionPane.OK_OPTION){
            try{
                String name = nameField.getText();
                String contact = contactField.getText();
                String email = emailField.getText();
                String password = new String(passField.getPassword());
                int roomNum = (int)roomSelect.getSelectedItem();
                double paymentAmount = Double.parseDouble(initialPayment.getText());

                Room assigned = null;
                for(Room r : rooms){
                    if(r.number == roomNum){
                        assigned = r;
                        break;
                    }
                }
                if(assigned == null){
                    JOptionPane.showMessageDialog(parent, "Room not found!"); return;
                }
                if(assigned.occupied){
                    JOptionPane.showMessageDialog(parent, "Room already occupied!"); return;
                }

                tenants.add(new Tenant(name,password,roomNum,contact,email));
                assigned.occupied = true;
                payments.add(new Payment(name, paymentAmount));
                JOptionPane.showMessageDialog(parent, "Account created! Initial payment recorded.");
            } catch(Exception ex){
                JOptionPane.showMessageDialog(parent, "Invalid input!");
            }
        }
    }

    static void forgotPassword(JFrame parent){
        String input = JOptionPane.showInputDialog(parent, "Enter your registered Contact Number or Gmail:");
        Tenant tenant = tenants.stream().filter(t->t.contact.equals(input) || t.email.equals(input)).findFirst().orElse(null);
        if(tenant != null){
            int code = (int)(Math.random()*9000)+1000;
            JOptionPane.showMessageDialog(parent, "Verification code sent: " + code);
            String enteredCode = JOptionPane.showInputDialog(parent,"Enter verification code:");
            if(enteredCode.equals(""+code)){
                JPasswordField newPass = new JPasswordField();
                int res = JOptionPane.showConfirmDialog(parent, new Object[]{"New Password:", newPass},"Reset Password", JOptionPane.OK_CANCEL_OPTION);
                if(res==JOptionPane.OK_OPTION){
                    tenant.password = new String(newPass.getPassword());
                    JOptionPane.showMessageDialog(parent,"Password updated successfully!");
                }
            } else JOptionPane.showMessageDialog(parent,"Incorrect code!");
        } else JOptionPane.showMessageDialog(parent,"Contact number or Gmail not found!");
    }

    static void forgotContact(JFrame parent){
        String gmail = JOptionPane.showInputDialog(parent, "Enter your registered Gmail:");
        Tenant tenant = tenants.stream().filter(t->t.email.equals(gmail)).findFirst().orElse(null);
        if(tenant != null){
            int code = (int)(Math.random()*9000)+1000;
            JOptionPane.showMessageDialog(parent,"Verification code sent to your Gmail: "+code);
            String enteredCode = JOptionPane.showInputDialog(parent,"Enter verification code:");
            if(enteredCode.equals(""+code)){
                JTextField newContact = new JTextField(tenant.contact);
                int res = JOptionPane.showConfirmDialog(parent,new Object[]{"New Contact Number:",newContact},"Update Contact",JOptionPane.OK_CANCEL_OPTION);
                if(res==JOptionPane.OK_OPTION){
                    tenant.contact = newContact.getText();
                    JOptionPane.showMessageDialog(parent,"Contact number updated successfully!");
                }
            } else JOptionPane.showMessageDialog(parent,"Incorrect code!");
        } else JOptionPane.showMessageDialog(parent,"Gmail not found!");
    }

    static void openAdminDashboard(){
        JFrame frame = new JFrame("Admin Dashboard");
        frame.setSize(900,600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        frame.add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane();
        frame.add(split, BorderLayout.CENTER);
        split.setDividerLocation(200);

        JPanel menu = new JPanel(new GridLayout(0,1));
        JButton tenantsBtn = new JButton("Tenants");
        JButton roomsBtn = new JButton("Rooms");
        JButton paymentsBtn = new JButton("Payments");
        JButton feedbackBtn = new JButton("Feedback");
        JButton logoutBtn = new JButton("Logout");

        for(JButton b : new JButton[]{tenantsBtn, roomsBtn, paymentsBtn, feedbackBtn, logoutBtn}) {
            menu.add(b);
        }
        split.setLeftComponent(menu);

        JPanel content = new JPanel(new BorderLayout());
        split.setRightComponent(content);
        JTable table = new JTable();
        content.add(new JScrollPane(table), BorderLayout.CENTER);

        tenantsBtn.addActionListener(e -> {
            String[] cols = {"Username","Contact","Gmail","Room #"};
            DefaultTableModel model = new DefaultTableModel(cols,0);
            for(Tenant t : tenants) model.addRow(new Object[]{t.username,t.contact,t.email,t.roomNumber});
            table.setModel(model);
        });

        roomsBtn.addActionListener(e -> {
            String[] cols = {"Room #","Occupied"};
            DefaultTableModel model = new DefaultTableModel(cols,0);
            for(Room r : rooms) model.addRow(new Object[]{r.number, r.occupied ? "Yes" : "No"});
            table.setModel(model);
        });

        paymentsBtn.addActionListener(e -> {
            String[] cols = {"Tenant","Amount","Paid"};
            DefaultTableModel model = new DefaultTableModel(cols,0);
            for(Payment p : payments) model.addRow(new Object[]{p.tenantUsername,p.amount,p.paid ? "Yes" : "No"});
            table.setModel(model);
        });

        feedbackBtn.addActionListener(e -> {
            String[] cols = {"Tenant","Message"};
            DefaultTableModel model = new DefaultTableModel(cols,0);
            for(Feedback f : feedbacks) model.addRow(new Object[]{f.tenantUsername,f.message});
            table.setModel(model);
        });

        logoutBtn.addActionListener(e -> {
            frame.dispose();
            main(null);
        });

        frame.setVisible(true);
    }

    static void openTenantDashboard(Tenant tenant){
        JFrame frame = new JFrame("Tenant Dashboard");
        frame.setSize(700,500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Welcome, " + tenant.username);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        frame.add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane();
        frame.add(split, BorderLayout.CENTER);
        split.setDividerLocation(150);

        JPanel menu = new JPanel(new GridLayout(0,1));
        JButton infoBtn = new JButton("My Info");
        JButton paymentsBtn = new JButton("Payments");
        JButton fbBtn = new JButton("Feedback");
        JButton availRoomBtn = new JButton("Available Rooms");
        JButton updateBtn = new JButton("Update Info");
        JButton logoutBtn = new JButton("Logout");
        for(JButton b : new JButton[]{infoBtn, paymentsBtn, fbBtn, availRoomBtn, updateBtn, logoutBtn}) menu.add(b);
        split.setLeftComponent(menu);

        JPanel content = new JPanel(new BorderLayout());
        split.setRightComponent(content);
        JTable table = new JTable();
        content.add(new JScrollPane(table), BorderLayout.CENTER);

        infoBtn.addActionListener(e -> {
            String[] cols = {"Field","Value"};
            DefaultTableModel model = new DefaultTableModel(cols,0);
            model.addRow(new Object[]{"Username",tenant.username});
            model.addRow(new Object[]{"Room Number",tenant.roomNumber});
            model.addRow(new Object[]{"Contact",tenant.contact});
            model.addRow(new Object[]{"Gmail",tenant.email});
            table.setModel(model);
            content.removeAll();
            content.add(new JScrollPane(table), BorderLayout.CENTER);
            content.revalidate();
            content.repaint();
        });

        paymentsBtn.addActionListener(e -> {
            String[] cols = {"Amount","Paid"};
            DefaultTableModel model = new DefaultTableModel(cols,0);
            for(Payment p : payments) if(p.tenantUsername.equals(tenant.username)) model.addRow(new Object[]{p.amount,p.paid ? "Yes" : "No"});
            table.setModel(model);
            JButton payBtn = new JButton("Mark Selected Paid");
            content.removeAll();
            content.add(new JScrollPane(table), BorderLayout.CENTER);
            content.add(payBtn, BorderLayout.SOUTH);
            content.revalidate();
            content.repaint();
            payBtn.addActionListener(ae -> {
                int row = table.getSelectedRow();
                if(row != -1){
                    int count=0;
                    for(Payment p : payments){
                        if(p.tenantUsername.equals(tenant.username)){
                            if(count == row){
                                p.paid = true;
                                model.setValueAt("Yes", row, 1);
                                break;
                            }
                            count++;
                        }
                    }
                }
            });
        });

        fbBtn.addActionListener(e -> {
            String msg = JOptionPane.showInputDialog(frame, "Enter feedback/suggestion/report:");
            if(msg != null && !msg.isEmpty()) feedbacks.add(new Feedback(tenant.username, msg));
        });

        availRoomBtn.addActionListener(e -> {
            String[] cols = {"Room Number"};
            DefaultTableModel model = new DefaultTableModel(cols, 0);
            for(Room r : rooms) if(!r.occupied) model.addRow(new Object[]{r.number});
            table.setModel(model);
            JButton reqBtn = new JButton("Request Room Transfer");
            content.removeAll();
            content.add(new JScrollPane(table), BorderLayout.CENTER);
            content.add(reqBtn, BorderLayout.SOUTH);
            content.revalidate();
            content.repaint();
            reqBtn.addActionListener(ae -> {
                int row = table.getSelectedRow();
                if(row != -1){
                    int newRoom = (int)table.getValueAt(row, 0);
                    feedbacks.add(new Feedback(tenant.username, "Request transfer to room "+newRoom));
                    JOptionPane.showMessageDialog(frame, "Room transfer request sent to admin!");
                }
            });
        });

        updateBtn.addActionListener(e -> {
            JPasswordField newPass = new JPasswordField();
            JTextField newContact = new JTextField(tenant.contact);
            Object[] msg = {"New Password:", newPass, "New Contact Number:", newContact};
            int res = JOptionPane.showConfirmDialog(frame, msg, "Update Info", JOptionPane.OK_CANCEL_OPTION);
            if(res == JOptionPane.OK_OPTION){
                if(newPass.getPassword().length > 0) tenant.password = new String(newPass.getPassword());
                tenant.contact = newContact.getText();
                JOptionPane.showMessageDialog(frame, "Info updated successfully!");
            }
        });

        logoutBtn.addActionListener(e -> {
            frame.dispose();
            main(null);
        });

        frame.setVisible(true);
    }
}
