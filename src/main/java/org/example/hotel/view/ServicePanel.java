package org.example.hotel.view;

import org.example.hotel.controller.*;
import org.example.hotel.model.entity.*;
import org.example.hotel.util.PdfExporter;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ServicePanel extends JPanel {
    private final ServiceController  serviceCtrl;
    private final BookingController  bookingCtrl;
    private final EmployeeController employeeCtrl;

    private JTable            serviceTable;
    private DefaultTableModel serviceModel;
    private JTextField        searchField;
    private JComboBox<String> searchTypeCombo;

    private static final String S_ALL  = "Tat ca";
    private static final String S_NAME = "Ten dich vu";
    private static final String S_ID   = "Ma dich vu";

    public ServicePanel(ServiceController serviceCtrl, BookingController bookingCtrl, EmployeeController employeeCtrl) {
        this.serviceCtrl  = serviceCtrl;
        this.bookingCtrl  = bookingCtrl;
        this.employeeCtrl = employeeCtrl;
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
        loadServices();
    }

    private void buildUI() {
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(UIComponents.headerPanel("Dich vu", "Quan ly danh muc dich vu khach san"), BorderLayout.NORTH);
        northPanel.add(buildToolbar(), BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Ten dich vu", "Don gia", "Don vi"};
        serviceTable = UIComponents.styledTable(cols);
        serviceModel = (DefaultTableModel) serviceTable.getModel();

        JPanel tableCard = UIComponents.cardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(UIComponents.styledScrollPane(serviceTable), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(0, 6));
        toolbar.setOpaque(false);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchRow.setOpaque(false);

        searchTypeCombo = UIComponents.styledComboBox();
        searchTypeCombo.addItem(S_ALL); searchTypeCombo.addItem(S_NAME); searchTypeCombo.addItem(S_ID);
        searchTypeCombo.setPreferredSize(new Dimension(140, 34));
        searchTypeCombo.addActionListener(e -> updatePlaceholder());

        searchField = UIComponents.styledTextField("Tim tat ca...");
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.addActionListener(e -> loadServices());

        JButton searchBtn  = UIComponents.primaryButton("Tim");
        JButton refreshBtn = UIComponents.ghostButton("Lam moi");
        searchBtn.setPreferredSize(new Dimension(70, 34));
        refreshBtn.setPreferredSize(new Dimension(80, 34));
        searchBtn.addActionListener(e  -> loadServices());
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadServices(); });

        searchRow.add(searchTypeCombo); searchRow.add(searchField); searchRow.add(searchBtn); searchRow.add(refreshBtn);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actionRow.setOpaque(false);

        JButton addBtn    = UIComponents.successButton("+ Them dich vu");
        JButton editBtn   = UIComponents.primaryButton("Sua");
        JButton deleteBtn = UIComponents.dangerButton("Xoa");
        JButton useBtn    = UIComponents.primaryButton("Ghi nhan su dung");
        JButton pdfBtn    = UIComponents.ghostButton("Xuat PDF");

        addBtn.addActionListener(e    -> showAddServiceDialog());
        editBtn.addActionListener(e   -> showEditServiceDialog());
        deleteBtn.addActionListener(e -> deleteService());
        useBtn.addActionListener(e    -> showUsageDialog());
        pdfBtn.addActionListener(e    -> PdfExporter.exportTableToPdf(serviceTable, "DANH MUC DICH VU"));

        actionRow.add(addBtn); actionRow.add(editBtn); actionRow.add(deleteBtn);
        actionRow.add(Box.createHorizontalStrut(8)); actionRow.add(useBtn);
        actionRow.add(Box.createHorizontalStrut(12)); actionRow.add(pdfBtn);

        toolbar.add(searchRow,  BorderLayout.NORTH);
        toolbar.add(actionRow,  BorderLayout.SOUTH);
        return toolbar;
    }

    private void updatePlaceholder() {
        String hint = switch ((String) searchTypeCombo.getSelectedItem()) {
            case "Ten dich vu" -> "Nhap ten dich vu...";
            case "Ma dich vu"  -> "Nhap ma dich vu...";
            default            -> "Tim tat ca...";
        };
        searchField.putClientProperty("JTextField.placeholderText", hint);
        searchField.repaint();
    }

    public void loadServices() {
        serviceModel.setRowCount(0);
        String kw   = searchField != null ? searchField.getText().trim() : "";
        String type = searchTypeCombo != null ? (String) searchTypeCombo.getSelectedItem() : S_ALL;

        List<Service> list;
        if (kw.isEmpty() || S_ALL.equals(type)) {
            list = serviceCtrl.getAllServices();
        } else {
            list = switch (type) {
                case "Ma dich vu" -> { try { yield serviceCtrl.searchById(Integer.parseInt(kw)); } catch (NumberFormatException e) { warn("Ma dich vu phai la so!"); yield List.of(); } }
                case "Ten dich vu" -> serviceCtrl.searchByName(kw);
                default            -> serviceCtrl.getAll();
            };
        }
        for (Service s : list) {
            serviceModel.addRow(new Object[]{ s.getServiceId(), s.getServiceName(), String.format("%,.0f d", s.getPrice()), s.getUnit() });
        }
    }

    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg, "Canh bao", JOptionPane.WARNING_MESSAGE); }

    private void showAddServiceDialog() {
        JTextField nameField  = UIComponents.styledTextField("Ten dich vu");
        JTextField priceField = UIComponents.styledTextField("Don gia (VND)");
        JTextField unitField  = UIComponents.styledTextField("VD: luot, chai, dia");
        JPanel panel = new JPanel(new GridLayout(6, 1, 4, 4));
        panel.add(new JLabel("Ten dich vu:")); panel.add(nameField);
        panel.add(new JLabel("Don gia:"));     panel.add(priceField);
        panel.add(new JLabel("Don vi:"));      panel.add(unitField);
        if (JOptionPane.showConfirmDialog(this, panel, "Them dich vu", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try { serviceCtrl.addService(new Service(nameField.getText().trim(), new BigDecimal(priceField.getText().trim()), unitField.getText().trim())); loadServices(); JOptionPane.showMessageDialog(this, "Them dich vu thanh cong!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void showEditServiceDialog() {
        int row = serviceTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon dich vu!"); return; }
        Service svc = serviceCtrl.findById((int) serviceModel.getValueAt(row, 0));
        JTextField nameField  = UIComponents.styledTextField(""); nameField.setText(svc.getServiceName());
        JTextField priceField = UIComponents.styledTextField(""); priceField.setText(svc.getPrice().toPlainString());
        JTextField unitField  = UIComponents.styledTextField(""); unitField.setText(svc.getUnit() != null ? svc.getUnit() : "");
        JPanel panel = new JPanel(new GridLayout(6, 1, 4, 4));
        panel.add(new JLabel("Ten dich vu:")); panel.add(nameField);
        panel.add(new JLabel("Don gia:"));     panel.add(priceField);
        panel.add(new JLabel("Don vi:"));      panel.add(unitField);
        if (JOptionPane.showConfirmDialog(this, panel, "Sua dich vu", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try { svc.setServiceName(nameField.getText().trim()); svc.setPrice(new BigDecimal(priceField.getText().trim())); svc.setUnit(unitField.getText().trim()); serviceCtrl.updateService(svc); loadServices(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void deleteService() {
        int row = serviceTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon dich vu can xoa!"); return; }
        int id = (int) serviceModel.getValueAt(row, 0);
        Service svc = serviceCtrl.findById(id);
        boolean inUse = serviceCtrl.isInUse(id);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        DeleteDialog.Choice choice = DeleteDialog.showForService(owner, inUse);
        switch (choice) {
            case SOFT -> { serviceCtrl.softDeleteService(svc); loadServices(); JOptionPane.showMessageDialog(this, "Dich vu da duoc ngung cung cap."); }
            case HARD -> { try { serviceCtrl.hardDeleteService(svc); loadServices(); JOptionPane.showMessageDialog(this, "Da xoa hoan toan dich vu."); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); } }
            case CANCEL -> {}
        }
    }

    private void showUsageDialog() {
        List<Booking> active = bookingCtrl.getActiveBookings();
        if (active.isEmpty()) { JOptionPane.showMessageDialog(this, "Khong co dat phong nao dang hoat dong!"); return; }
        JComboBox<Booking> bookingCombo = UIComponents.styledComboBox();
        active.forEach(bookingCombo::addItem);
        bookingCombo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Booking b) setText("#" + b.getBookingId() + " - " + b.getCustomer().getFullName() + " - Phong " + b.getRoom().getRoomNumber());
                return this;
            }
        });
        JComboBox<Service>  svcCombo = UIComponents.styledComboBox(); serviceCtrl.getAllServices().forEach(svcCombo::addItem);
        JComboBox<Employee> empCombo = UIComponents.styledComboBox(); employeeCtrl.getActive().forEach(empCombo::addItem);
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1)); qtySpinner.setFont(AppTheme.FONT_BODY);
        JPanel panel = new JPanel(new GridLayout(8, 1, 4, 4));
        panel.add(new JLabel("Dat phong:")); panel.add(bookingCombo);
        panel.add(new JLabel("Dich vu:"));  panel.add(svcCombo);
        panel.add(new JLabel("So luong:")); panel.add(qtySpinner);
        panel.add(new JLabel("Nhan vien:")); panel.add(empCombo);
        if (JOptionPane.showConfirmDialog(this, panel, "Ghi nhan su dung dich vu", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Booking b = (Booking) bookingCombo.getSelectedItem();
                Service s = (Service) svcCombo.getSelectedItem();
                serviceCtrl.addUsage(b, s, (int) qtySpinner.getValue(), (Employee) empCombo.getSelectedItem());
                JOptionPane.showMessageDialog(this, "Da ghi nhan su dung dich vu!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
        }
    }
}