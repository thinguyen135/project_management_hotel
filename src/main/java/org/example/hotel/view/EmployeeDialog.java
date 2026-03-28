package org.example.hotel.view;


import org.example.hotel.model.entity.Employee;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EmployeeDialog extends JDialog {
    private boolean confirmed = false;
    private Employee employee;

    private JTextField nameField, phoneField, emailField, salaryField, dobField;
    private JComboBox<Employee.Gender> genderCombo;
    private JComboBox<String> positionCombo;
    private JComboBox<Employee> managerCombo;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] POSITIONS = {
            "Quản lý", "Lễ tân", "Buồng phòng", "Bảo vệ",
            "Kế toán", "Phục vụ", "Kỹ thuật", "Bếp"
    };

    public EmployeeDialog(Frame parent, Employee existing, List<Employee> allEmployees) {
        super(parent, existing == null ? "Thêm nhân viên mới" : "Chỉnh sửa nhân viên", true);
        this.employee = existing == null ? new Employee() : existing;
        buildUI(existing != null, allEmployees);
        pack();
        setMinimumSize(new Dimension(500, 0));
        setLocationRelativeTo(parent);
    }

    private void buildUI(boolean isEdit, List<Employee> allEmployees) {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBorder(new EmptyBorder(24, 24, 16, 24));
        main.setBackground(AppTheme.BG_CARD);

        JLabel title = new JLabel(isEdit ? "✏ Cập nhật nhân viên" : "➕ Thêm nhân viên mới");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY);
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        nameField   = UIComponents.styledTextField("Nhập họ tên đầy đủ");
        phoneField  = UIComponents.styledTextField("VD: 0901234567");
        emailField  = UIComponents.styledTextField("email@company.com");
        salaryField = UIComponents.styledTextField("VD: 8000000");
        dobField    = UIComponents.styledTextField("dd/MM/yyyy");

        genderCombo = UIComponents.styledComboBox();
        for (Employee.Gender g : Employee.Gender.values()) genderCombo.addItem(g);

        positionCombo = UIComponents.styledComboBox();
        for (String p : POSITIONS) positionCombo.addItem(p);

        managerCombo = UIComponents.styledComboBox();
        managerCombo.addItem(null); // no manager
        allEmployees.forEach(managerCombo::addItem);
        managerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value == null ? "— Không có quản lý —" : value.toString());
                return this;
            }
        });

        // Prefill if editing
        if (isEdit) {
            nameField.setText(employee.getFullName());
            phoneField.setText(employee.getPhone());
            emailField.setText(employee.getEmail() != null ? employee.getEmail() : "");
            salaryField.setText(employee.getSalary() != null ? employee.getSalary().toPlainString() : "");
            if (employee.getDob() != null) dobField.setText(employee.getDob().format(DATE_FMT));
            if (employee.getGender() != null) genderCombo.setSelectedItem(employee.getGender());
            if (employee.getPosition() != null) positionCombo.setSelectedItem(employee.getPosition());
            if (employee.getManager() != null) managerCombo.setSelectedItem(employee.getManager());
        }

        addRow(form, gbc, 0, "Họ và tên *",   nameField);
        addRow(form, gbc, 1, "Giới tính *",    genderCombo);
        addRow(form, gbc, 2, "Ngày sinh",       dobField);
        addRow(form, gbc, 3, "Chức vụ",         positionCombo);
        addRow(form, gbc, 4, "Điện thoại *",    phoneField);
        addRow(form, gbc, 5, "Email",            emailField);
        addRow(form, gbc, 6, "Lương (VND)",      salaryField);
        addRow(form, gbc, 7, "Quản lý trực tiếp", managerCombo);

        main.add(form, BorderLayout.CENTER);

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
        if (nameField.getText().isBlank() || phoneField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền các trường bắt buộc (*)",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        employee.setFullName(nameField.getText().trim());
        employee.setPhone(phoneField.getText().trim());
        employee.setEmail(emailField.getText().isBlank() ? null : emailField.getText().trim());
        employee.setGender((Employee.Gender) genderCombo.getSelectedItem());
        employee.setPosition((String) positionCombo.getSelectedItem());
        employee.setManager((Employee) managerCombo.getSelectedItem());
        if (!salaryField.getText().isBlank()) {
            try { employee.setSalary(new BigDecimal(salaryField.getText().trim())); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lương không hợp lệ!"); return; }
        }
        if (!dobField.getText().isBlank()) {
            try { employee.setDob(LocalDate.parse(dobField.getText().trim(), DATE_FMT)); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Ngày sinh không hợp lệ!"); return; }
        }
        if (employee.getHireDate() == null) employee.setHireDate(LocalDate.now());
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed()    { return confirmed; }
    public Employee getEmployee()   { return employee; }
}