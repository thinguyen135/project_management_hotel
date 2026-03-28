package org.example.hotel.view;

import org.example.hotel.controller.EmployeeController;
import org.example.hotel.model.entity.Employee;
import org.example.hotel.util.PdfExporter;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class EmployeePanel extends JPanel {
    private final EmployeeController controller;

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private JComboBox<String> searchTypeCombo;
    private JCheckBox         activeOnlyCheck;
    
    // Khai báo 2 biến để lưu trữ nhãn số lượng nhân viên
    private JLabel            lblTotalEmployees;
    private JLabel            lblActiveEmployees;

    private static final String S_ALL      = "Tất cả";
    private static final String S_NAME     = "Họ tên";
    private static final String S_ID       = "Mã nhân viên";
    private static final String S_PHONE    = "Điện thoại";
    private static final String S_POSITION = "Chức vụ";

    public EmployeePanel(EmployeeController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
        loadData();
    }

    private void buildUI() {
        // ── NORTH ─────────────────────────────────────────────────────
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(UIComponents.headerPanel("Nhân viên", "Quản lý thông tin nhân viên"), BorderLayout.NORTH);
        northPanel.add(buildStatsRow(), BorderLayout.CENTER);
        northPanel.add(buildToolbar(), BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        // ── CENTER: table ─────────────────────────────────────────────
        String[] cols = {"ID", "Họ tên", "Giới tính", "Chức vụ", "Điện thoại",
                "Email", "Lương", "Ngày vào làm", "Trạng thái"};
        table      = UIComponents.styledTable(cols);
        tableModel = (DefaultTableModel) table.getModel();

        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                                                                     boolean sel, boolean foc, int r, int c) {
                JLabel lbl = new JLabel(v != null ? v.toString() : "", SwingConstants.CENTER);
                lbl.setFont(AppTheme.FONT_SMALL); lbl.setOpaque(true);
                if (!sel) {
                    boolean active = "Dang lam".equals(v); // Sửa lại cho khớp với text ở hàm loadData
                    lbl.setBackground(active ? new Color(0xD3F9D8) : new Color(0xFFE3E3));
                    lbl.setForeground(active ? AppTheme.SUCCESS : AppTheme.DANGER);
                } else { lbl.setBackground(AppTheme.TABLE_SELECT_BG); lbl.setForeground(AppTheme.TABLE_SELECT_FG); }
                return lbl;
            }
        });

        JPanel tableCard = UIComponents.cardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(UIComponents.styledScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 68));
        
        // Khởi tạo 2 Label với giá trị ban đầu từ DB
        lblTotalEmployees = new JLabel(String.valueOf(controller.getAll().size()));
        lblActiveEmployees = new JLabel(String.valueOf(controller.getActive().size()));

        row.add(buildMiniStat("Tổng nhân viên", lblTotalEmployees, AppTheme.PRIMARY));
        row.add(buildMiniStat("Đang làm việc", lblActiveEmployees, AppTheme.SUCCESS));
        return row;
    }

    private JPanel buildMiniStat(String label, JLabel valLbl, Color color) {
        JPanel card = new JPanel(new BorderLayout(8, 0));
        card.setBackground(AppTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(10, 16, 10, 16)));
                
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 20)); 
        valLbl.setForeground(color);
        
        JLabel nameLbl = new JLabel(label); 
        nameLbl.setFont(AppTheme.FONT_SMALL); 
        nameLbl.setForeground(AppTheme.TEXT_SECONDARY);
        
        card.add(valLbl, BorderLayout.CENTER);
        card.add(nameLbl, BorderLayout.SOUTH);
        return card;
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
        searchTypeCombo.addItem(S_POSITION);
        searchTypeCombo.setPreferredSize(new Dimension(148, 34));
        searchTypeCombo.addActionListener(e -> updatePlaceholder());

        searchField = UIComponents.styledTextField("Tìm tất cả...");
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.addActionListener(e -> loadData());

        activeOnlyCheck = new JCheckBox("Chỉ đang làm việc");
        activeOnlyCheck.setOpaque(false);
        activeOnlyCheck.setFont(AppTheme.FONT_BODY);
        activeOnlyCheck.setSelected(true);
        activeOnlyCheck.addActionListener(e -> loadData());

        JButton searchBtn  = UIComponents.primaryButton("Tìm kiếm");
        searchBtn.setPreferredSize(new Dimension(90, 34));
        searchBtn.addActionListener(e  -> loadData());
        
        // Đã xóa phần khởi tạo và cấu hình của refreshBtn ở đây

        searchRow.add(searchTypeCombo);
        searchRow.add(searchField);
        searchRow.add(searchBtn);
        searchRow.add(activeOnlyCheck);
        // Đã xóa searchRow.add(refreshBtn);

        // Row 2: Actions
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actionRow.setOpaque(false);

        JButton addBtn        = UIComponents.successButton("+ Thêm nhân viên");
        JButton editBtn       = UIComponents.primaryButton("Sửa");
        JButton deactivateBtn = UIComponents.dangerButton("Nghỉ việc");
        JButton pdfBtn        = UIComponents.ghostButton("Xuất PDF");

        addBtn.setPreferredSize(new Dimension(148, 34));
        editBtn.setPreferredSize(new Dimension(70, 34));
        deactivateBtn.setPreferredSize(new Dimension(90, 34));
        pdfBtn.setPreferredSize(new Dimension(85, 34));

        addBtn.addActionListener(e        -> showAddDialog());
        editBtn.addActionListener(e       -> showEditDialog());
        deactivateBtn.addActionListener(e -> deleteSelected());
        pdfBtn.addActionListener(e        -> PdfExporter.exportTableToPdf(table, "DANH SÁCH NHÂN VIÊN"));

        actionRow.add(addBtn);
        actionRow.add(editBtn);
        actionRow.add(deactivateBtn);
        actionRow.add(Box.createHorizontalStrut(12));
        actionRow.add(pdfBtn);

        toolbar.add(searchRow,  BorderLayout.NORTH);
        toolbar.add(actionRow,  BorderLayout.SOUTH);
        return toolbar;
    }

    private void updatePlaceholder() {
        String type = (String) searchTypeCombo.getSelectedItem();
        String hint = switch (type) {
            case S_ID       -> "Nhập mã nhân viên...";
            case S_NAME     -> "Nhập họ tên...";
            case S_PHONE    -> "Nhập số điện thoại...";
            case S_POSITION -> "Nhập chức vụ...";
            default         -> "Tìm tất cả...";
        };
        searchField.putClientProperty("JTextField.placeholderText", hint);
        searchField.repaint();
    }

    public void loadData() {
        // --- TỰ ĐỘNG CẬP NHẬT SỐ LƯỢNG TRÊN CÙNG ---
        if (lblTotalEmployees != null && lblActiveEmployees != null) {
            lblTotalEmployees.setText(String.valueOf(controller.getAll().size()));
            lblActiveEmployees.setText(String.valueOf(controller.getActive().size()));
        }
    
        tableModel.setRowCount(0);
        String kw   = searchField != null ? searchField.getText().trim() : "";
        String type = searchTypeCombo != null ? (String) searchTypeCombo.getSelectedItem() : S_ALL;
        boolean activeOnly = activeOnlyCheck != null && activeOnlyCheck.isSelected();

        List<Employee> list;
        if (kw.isEmpty() || S_ALL.equals(type)) {
            list = activeOnly ? controller.getActive() : controller.getAll();
        } else {
            list = switch (type) {
                case S_ID -> {
                    try { yield controller.searchById(Integer.parseInt(kw)); }
                    catch (NumberFormatException e) { warn("Mã nhân viên phải là số!"); yield List.of(); }
                }
                case S_NAME     -> controller.searchByName(kw);
                case S_PHONE    -> controller.searchByPhone(kw);
                case S_POSITION -> controller.searchByPosition(kw);
                default         -> controller.getAll();
            };
            if (activeOnly) list = list.stream().filter(Employee::getIsActive).collect(Collectors.toList());
        }
        for (Employee e : list) {
            tableModel.addRow(new Object[]{
                    e.getEmployeeId(), e.getFullName(), e.getGender(),
                    e.getPosition(), e.getPhone(), e.getEmail() != null ? e.getEmail() : "—",
                    e.getSalary() != null ? e.getSalary() + " VND" : "—",
                    e.getHireDate(), e.getIsActive() ? "Dang lam" : "Da nghi"
            });
        }
    }

    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE); }

    private void showAddDialog() {
        EmployeeDialog dialog = new EmployeeDialog((Frame) SwingUtilities.getWindowAncestor(this), null, controller.getActive());
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try { 
                controller.addEmployee(dialog.getEmployee()); 
                loadData(); 
                JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!"); 
            }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên!"); return; }
        int id = Integer.parseInt(tableModel.getValueAt(table.convertRowIndexToModel(row), 0).toString());
        Employee emp = controller.findById(id);
        EmployeeDialog dialog = new EmployeeDialog((Frame) SwingUtilities.getWindowAncestor(this), emp, controller.getActive());
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try { 
                controller.updateEmployee(dialog.getEmployee()); 
                loadData(); 
            }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần xóa!"); return; }
        int id = Integer.parseInt(tableModel.getValueAt(table.convertRowIndexToModel(row), 0).toString());
        Employee emp = controller.findById(id);
        
        // Đoạn này phụ thuộc vào DeleteDialog của bạn (như code cũ)
        boolean hasBookings = controller.hasActiveBookings(id);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        DeleteDialog.Choice choice = DeleteDialog.showForEmployee(owner, hasBookings);
        switch (choice) {
            case SOFT -> { 
                controller.softDeleteEmployee(emp); 
                loadData(); 
                JOptionPane.showMessageDialog(this, "Nhân viên đã được đánh dấu nghỉ việc."); 
            }
            case HARD -> {
                try { 
                    controller.hardDeleteEmployee(emp); 
                    loadData(); 
                    JOptionPane.showMessageDialog(this, "Đã xóa hoàn toàn nhân viên."); 
                }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
            }
            case CANCEL -> {}
        }
    }
}