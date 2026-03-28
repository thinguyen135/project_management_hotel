package org.example.hotel.view;

import org.example.hotel.model.entity.Customer;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CustomerDialog extends JDialog {
    private boolean confirmed = false;
    private Customer customer;

    private JTextField nameField, phoneField, emailField, idField, addressField, dobField;
    private JComboBox<Customer.Gender> genderCombo;
    private JComboBox<String> nationalityCombo;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public CustomerDialog(Frame parent, Customer existing) {
        super(parent, existing == null ? "Thêm khách hàng mới" : "Chỉnh sửa khách hàng", true);
        this.customer = existing == null ? new Customer() : existing;
        buildUI(existing != null);
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI(boolean isEdit) {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBorder(new EmptyBorder(24, 24, 16, 24));
        main.setBackground(AppTheme.BG_CARD);

        // Title
        JLabel title = new JLabel(isEdit ? "✏ Cập nhật thông tin" : "➕ Thêm khách hàng mới");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY);
        main.add(title, BorderLayout.NORTH);

        // Form grid
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        nameField     = UIComponents.styledTextField("Nhập họ tên đầy đủ");
        phoneField    = UIComponents.styledTextField("VD: 0901234567");
        emailField    = UIComponents.styledTextField("VD: email@gmail.com");
        idField       = UIComponents.styledTextField("CCCD hoặc Passport");
        addressField  = UIComponents.styledTextField("Địa chỉ thường trú");
        dobField      = UIComponents.styledTextField("dd/MM/yyyy");

        genderCombo = UIComponents.styledComboBox();
        for (Customer.Gender g : Customer.Gender.values()) genderCombo.addItem(g);

        nationalityCombo = UIComponents.styledComboBox();
        nationalityCombo.addItem("Vietnam");
        nationalityCombo.addItem("USA");
        nationalityCombo.addItem("Japan");
        nationalityCombo.addItem("Korea");
        nationalityCombo.addItem("China");
        nationalityCombo.addItem("Other");

        // Prefill if editing
        if (isEdit) {
            nameField.setText(customer.getFullName());
            phoneField.setText(customer.getPhone());
            emailField.setText(customer.getEmail() != null ? customer.getEmail() : "");
            idField.setText(customer.getIdentityNumber());
            addressField.setText(customer.getAddress() != null ? customer.getAddress() : "");
            if (customer.getDob() != null) dobField.setText(customer.getDob().format(DATE_FMT));
            if (customer.getGender() != null) genderCombo.setSelectedItem(customer.getGender());
            nationalityCombo.setSelectedItem(customer.getNationality());
        }

        addFormRow(form, gbc, 0, "Họ và tên *", nameField);
        addFormRow(form, gbc, 1, "Giới tính *", genderCombo);
        addFormRow(form, gbc, 2, "Ngày sinh", dobField);
        addFormRow(form, gbc, 3, "Điện thoại *", phoneField);
        addFormRow(form, gbc, 4, "Email", emailField);
        addFormRow(form, gbc, 5, "CCCD/Passport *", idField);
        addFormRow(form, gbc, 6, "Quốc tịch", nationalityCombo);
        addFormRow(form, gbc, 7, "Địa chỉ", addressField);

        main.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(AppTheme.BG_CARD);
        JButton cancelBtn = new JButton("Hủy");
        cancelBtn.setFont(AppTheme.FONT_BUTTON);
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = UIComponents.primaryButton(isEdit ? "💾 Cập nhật" : "✅ Thêm");
        saveBtn.addActionListener(e -> onSave());

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        main.add(btnRow, BorderLayout.SOUTH);

        setContentPane(main);
        setMinimumSize(new Dimension(480, 0));
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_BODY);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        form.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(comp, gbc);
    }

    private void onSave() {
        if (nameField.getText().isBlank() || phoneField.getText().isBlank() || idField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền các trường bắt buộc (*)", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        customer.setFullName(nameField.getText().trim());
        customer.setPhone(phoneField.getText().trim());
        customer.setEmail(emailField.getText().isBlank() ? null : emailField.getText().trim());
        customer.setIdentityNumber(idField.getText().trim());
        customer.setAddress(addressField.getText().isBlank() ? null : addressField.getText().trim());
        customer.setGender((Customer.Gender) genderCombo.getSelectedItem());
        customer.setNationality((String) nationalityCombo.getSelectedItem());
        if (!dobField.getText().isBlank()) {
            try { customer.setDob(LocalDate.parse(dobField.getText().trim(), DATE_FMT)); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Định dạng ngày sinh không hợp lệ (dd/MM/yyyy)"); return; }
        }
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public Customer getCustomer() { return customer; }
}
