package org.example.hotel.view;

import org.example.hotel.controller.CustomerController;
import org.example.hotel.model.entity.Customer;
import org.example.hotel.util.PdfExporter;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {
    private final CustomerController controller;

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private JComboBox<String> searchTypeCombo;

    private static final String S_ALL      = "Tất cả";
    private static final String S_NAME     = "Họ tên";
    private static final String S_ID       = "Mã khách";
    private static final String S_PHONE    = "Điện thoại";
    private static final String S_EMAIL    = "Email";
    private static final String S_IDENTITY = "CCCD/Passport";

    public CustomerPanel(CustomerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
        loadData();
    }

    private void buildUI() {
        // ── NORTH: header + toolbar ───────────────────────────────────
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(UIComponents.headerPanel("Khách hàng", "Quản lý danh sách khách hàng"), BorderLayout.NORTH);
        northPanel.add(buildToolbar(), BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        // ── CENTER: table ─────────────────────────────────────────────
        String[] cols = {"ID", "Họ tên", "Giới tính", "Ngày sinh", "Điện thoại", "Email", "CCCD/Passport", "Quốc tịch"};
        table      = UIComponents.styledTable(cols);
        tableModel = (DefaultTableModel) table.getModel();

        JPanel tableCard = UIComponents.cardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(UIComponents.styledScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(0, 6));
        toolbar.setOpaque(false);

        // Row 1: Search
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchRow.setOpaque(false);

        searchTypeCombo = UIComponents.styledComboBox();
        searchTypeCombo.addItem(S_ALL);
        searchTypeCombo.addItem(S_NAME);
        searchTypeCombo.addItem(S_ID);
        searchTypeCombo.addItem(S_PHONE);
        searchTypeCombo.addItem(S_EMAIL);
        searchTypeCombo.addItem(S_IDENTITY);
        searchTypeCombo.setPreferredSize(new Dimension(148, 34));
        searchTypeCombo.addActionListener(e -> updatePlaceholder());

        searchField = UIComponents.styledTextField("Tìm tất cả...");
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.addActionListener(e -> loadData());

        JButton searchBtn  = UIComponents.primaryButton("Tìm kiếm");
        JButton refreshBtn = UIComponents.ghostButton("Làm mới");
        searchBtn.setPreferredSize(new Dimension(90, 34));
        refreshBtn.setPreferredSize(new Dimension(80, 34));

        searchBtn.addActionListener(e  -> loadData());
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadData(); });

        searchRow.add(searchTypeCombo);
        searchRow.add(searchField);
        searchRow.add(searchBtn);
        searchRow.add(refreshBtn);

        // Row 2: Action buttons
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actionRow.setOpaque(false);

        JButton addBtn    = UIComponents.successButton("+ Thêm mới");
        JButton editBtn   = UIComponents.primaryButton("Sửa");
        JButton deleteBtn = UIComponents.dangerButton("Xoa");
        JButton pdfBtn    = UIComponents.ghostButton("Xuất PDF");

        addBtn.setPreferredSize(new Dimension(110, 34));
        editBtn.setPreferredSize(new Dimension(70, 34));
        deleteBtn.setPreferredSize(new Dimension(70, 34));
        pdfBtn.setPreferredSize(new Dimension(85, 34));

        addBtn.addActionListener(e    -> showAddDialog());
        editBtn.addActionListener(e   -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        pdfBtn.addActionListener(e    -> PdfExporter.exportTableToPdf(table, "DANH SÁCH KHÁCH HÀNG"));

        actionRow.add(addBtn);
        actionRow.add(editBtn);
        actionRow.add(deleteBtn);
        actionRow.add(Box.createHorizontalStrut(12));
        actionRow.add(pdfBtn);

        toolbar.add(searchRow, BorderLayout.NORTH);
        toolbar.add(actionRow, BorderLayout.SOUTH);
        return toolbar;
    }

    private void updatePlaceholder() {
        String type = (String) searchTypeCombo.getSelectedItem();
        String hint = switch (type) {
            case S_ID       -> "Nhập mã khách hàng...";
            case S_NAME     -> "Nhập họ tên...";
            case S_PHONE    -> "Nhập số điện thoại...";
            case S_EMAIL    -> "Nhập email...";
            case S_IDENTITY -> "Nhập CCCD/Passport...";
            default         -> "Tìm tất cả...";
        };
        searchField.putClientProperty("JTextField.placeholderText", hint);
        searchField.repaint();
    }

    public void loadData() {
        tableModel.setRowCount(0);
        String kw   = searchField != null ? searchField.getText().trim() : "";
        String type = searchTypeCombo != null ? (String) searchTypeCombo.getSelectedItem() : S_ALL;

        List<Customer> list;
        if (kw.isEmpty() || S_ALL.equals(type)) {
            list = controller.getAllCustomers();
        } else {
            list = switch (type) {
                case S_ID -> {
                    try { yield controller.searchById(Integer.parseInt(kw)); }
                    catch (NumberFormatException e) { warn("Mã khách hàng phải là số!"); yield List.of(); }
                }
                case S_NAME     -> controller.searchByName(kw);
                case S_PHONE    -> controller.searchByPhone(kw);
                case S_EMAIL    -> controller.searchByEmail(kw);
                case S_IDENTITY -> controller.searchByIdentity(kw);
                default         -> controller.getAllCustomers();
            };
        }
        for (Customer c : list) {
            tableModel.addRow(new Object[]{
                    c.getCustomerId(), c.getFullName(), c.getGender(),
                    c.getDob(), c.getPhone(), c.getEmail(),
                    c.getIdentityNumber(), c.getNationality()
            });
        }
    }

    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE); }

    private void showAddDialog() {
        CustomerDialog dialog = new CustomerDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try { controller.addCustomer(dialog.getCustomer()); loadData(); JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một khách hàng!"); return; }
        int id = Integer.parseInt(tableModel.getValueAt(table.convertRowIndexToModel(row), 0).toString());
        Customer customer = controller.findById(id);
        CustomerDialog dialog = new CustomerDialog((Frame) SwingUtilities.getWindowAncestor(this), customer);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try { controller.updateCustomer(dialog.getCustomer()); loadData(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần xóa!"); return; }
        int id = Integer.parseInt(tableModel.getValueAt(table.convertRowIndexToModel(row), 0).toString());
        Customer customer = controller.findById(id);
        boolean hasBookings = controller.hasActiveBookings(id);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        DeleteDialog.Choice choice = DeleteDialog.showForCustomer(owner, hasBookings);
        switch (choice) {
            case SOFT -> { controller.softDeleteCustomer(customer); loadData(); JOptionPane.showMessageDialog(this, "Da vô hiệu hoá khách hàng."); }
            case HARD -> {
                try { controller.hardDeleteCustomer(customer); loadData(); JOptionPane.showMessageDialog(this, "Da xóa hoàn toàn khách hàng."); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
            }
            case CANCEL -> {}
        }
    }
}