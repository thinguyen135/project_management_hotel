package org.example.hotel.view;

import org.example.hotel.controller.CustomerController;
import org.example.hotel.controller.EmployeeController;
import org.example.hotel.controller.RoomController;
import org.example.hotel.model.entity.Customer;
import org.example.hotel.model.entity.Employee;
import org.example.hotel.model.entity.Room;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BookingDialog extends JDialog {
    private boolean confirmed = false;

    private Customer selectedCustomer;
    private Room selectedRoom;
    private Employee selectedEmployee;
    private LocalDateTime checkIn, checkOut;

    private JComboBox<Customer> customerCombo;
    private JComboBox<Room>     roomCombo;
    private JComboBox<Employee> employeeCombo;
    private JTextField checkInField, checkOutField, notesField;

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public BookingDialog(Frame parent,
                         CustomerController customerCtrl,
                         RoomController roomCtrl,
                         EmployeeController employeeCtrl) {
        super(parent, "Tạo đặt phòng mới", true);
        buildUI(customerCtrl, roomCtrl, employeeCtrl);
        pack();
        setMinimumSize(new Dimension(520, 0));
        setLocationRelativeTo(parent);
    }

    private void buildUI(CustomerController customerCtrl,
                         RoomController roomCtrl,
                         EmployeeController employeeCtrl) {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBorder(new EmptyBorder(24, 24, 16, 24));
        main.setBackground(AppTheme.BG_CARD);

        JLabel title = new JLabel("📋 Tạo đặt phòng mới");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY);
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Combos
        customerCombo = UIComponents.styledComboBox();
        customerCtrl.getAllCustomers().forEach(customerCombo::addItem);

        roomCombo = UIComponents.styledComboBox();
        roomCtrl.getAvailableRooms().forEach(roomCombo::addItem);

        employeeCombo = UIComponents.styledComboBox();
        employeeCtrl.getActive().forEach(employeeCombo::addItem);

        // Date fields
        checkInField  = UIComponents.styledTextField("dd/MM/yyyy HH:mm");
        checkOutField = UIComponents.styledTextField("dd/MM/yyyy HH:mm");
        notesField    = UIComponents.styledTextField("Ghi chú (tùy chọn)");

        // Room info panel
        JPanel roomInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roomInfo.setOpaque(false);
        JLabel roomInfoLbl = new JLabel("Chọn phòng để xem giá");
        roomInfoLbl.setFont(AppTheme.FONT_SMALL);
        roomInfoLbl.setForeground(AppTheme.INFO);
        roomInfo.add(roomInfoLbl);
        roomCombo.addActionListener(e -> {
            Room r = (Room) roomCombo.getSelectedItem();
            if (r != null) roomInfoLbl.setText("💰 Giá: " +
                    r.getRoomType().getPricePerNight() + " VND/đêm  |  " +
                    "👥 Tối đa: " + r.getRoomType().getMaxPeople() + " người");
        });

        addRow(form, gbc, 0, "Khách hàng *", customerCombo);
        addRow(form, gbc, 1, "Phòng *", roomCombo);
        addRow(form, gbc, 2, "", roomInfo);
        addRow(form, gbc, 3, "Check-in *", checkInField);
        addRow(form, gbc, 4, "Check-out *", checkOutField);
        addRow(form, gbc, 5, "Nhân viên tiếp nhận", employeeCombo);
        addRow(form, gbc, 6, "Ghi chú", notesField);

        main.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(AppTheme.BG_CARD);
        JButton cancelBtn = new JButton("Hủy");
        cancelBtn.setFont(AppTheme.FONT_BUTTON);
        cancelBtn.addActionListener(e -> dispose());
        JButton saveBtn = UIComponents.successButton("✅ Xác nhận đặt phòng");
        saveBtn.addActionListener(e -> onSave());
        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        main.add(btnRow, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row,
                        String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_BODY);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(160, 24));
        form.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(comp, gbc);
    }

    private void onSave() {
        if (checkInField.getText().isBlank() || checkOutField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập ngày check-in và check-out!");
            return;
        }
        try {
            checkIn  = LocalDateTime.parse(checkInField.getText().trim(), DT_FMT);
            checkOut = LocalDateTime.parse(checkOutField.getText().trim(), DT_FMT);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Định dạng ngày không hợp lệ! (dd/MM/yyyy HH:mm)");
            return;
        }
        if (!checkOut.isAfter(checkIn)) {
            JOptionPane.showMessageDialog(this, "Check-out phải sau Check-in!");
            return;
        }
        selectedCustomer = (Customer) customerCombo.getSelectedItem();
        selectedRoom     = (Room)     roomCombo.getSelectedItem();
        selectedEmployee = (Employee) employeeCombo.getSelectedItem();
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed()       { return confirmed; }
    public Customer getCustomer()      { return selectedCustomer; }
    public Room getRoom()              { return selectedRoom; }
    public Employee getEmployee()      { return selectedEmployee; }
    public LocalDateTime getCheckIn()  { return checkIn; }
    public LocalDateTime getCheckOut() { return checkOut; }
}
