package org.example.hotel.view;

import org.example.hotel.controller.BookingController;
import org.example.hotel.controller.EmployeeController;
import org.example.hotel.controller.InvoiceController;
import org.example.hotel.controller.ServiceController;
import org.example.hotel.model.entity.Booking;
import org.example.hotel.model.entity.Employee;
import org.example.hotel.model.entity.Invoice;
import org.example.hotel.model.entity.Payment;
import org.example.hotel.util.PdfExporter;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class InvoicePanel extends JPanel {
    private final InvoiceController  invoiceCtrl;
    private final BookingController  bookingCtrl;
    private final EmployeeController employeeCtrl;
    private final ServiceController  serviceCtrl;

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private JComboBox<String> searchTypeCombo;

    private static final String SEARCH_ALL      = "Tat ca";
    private static final String SEARCH_ID       = "Ma hoa don";
    private static final String SEARCH_CUSTOMER = "Ten khach hang";
    private static final String SEARCH_ROOM     = "So phong";
    private static final String SEARCH_CUST_ID  = "Ma khach hang";

    public InvoicePanel(InvoiceController invoiceCtrl, BookingController bookingCtrl,
                        EmployeeController employeeCtrl, ServiceController serviceCtrl) {
        this.invoiceCtrl  = invoiceCtrl;
        this.bookingCtrl  = bookingCtrl;
        this.employeeCtrl = employeeCtrl;
        this.serviceCtrl  = serviceCtrl;
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(UIComponents.headerPanel("Hoa don", "Tong hop va xuat hoa don thanh toan"), BorderLayout.NORTH);
        northPanel.add(buildToolbar(), BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Ma dat phong", "Khach hang", "Phong",
                "Tien phong", "Tien dich vu", "Tong cong", "Ngay tao", "Trang thai TT"};
        table      = UIComponents.styledTable(cols);
        tableModel = (DefaultTableModel) table.getModel();

        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = new JLabel(v != null ? v.toString() : "", SwingConstants.CENTER);
                lbl.setFont(AppTheme.FONT_SMALL); lbl.setOpaque(true);
                if (!sel) {
                    switch (v != null ? v.toString() : "") {
                        case "paid"           -> { lbl.setBackground(new Color(0xD3F9D8)); lbl.setForeground(AppTheme.SUCCESS); }
                        case "unpaid"         -> { lbl.setBackground(new Color(0xFFE3E3)); lbl.setForeground(AppTheme.DANGER); }
                        case "partially_paid" -> { lbl.setBackground(new Color(0xFFF3BF)); lbl.setForeground(AppTheme.WARNING); }
                        default               -> { lbl.setBackground(Color.WHITE); lbl.setForeground(AppTheme.TEXT_PRIMARY); }
                    }
                } else { lbl.setBackground(AppTheme.TABLE_SELECT_BG); lbl.setForeground(AppTheme.TABLE_SELECT_FG); }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        });

        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(rightAlign);
        table.getColumnModel().getColumn(5).setCellRenderer(rightAlign);
        table.getColumnModel().getColumn(6).setCellRenderer(rightAlign);

        JPanel tableCard = UIComponents.cardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(UIComponents.styledScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(0, 6));
        toolbar.setOpaque(false);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchRow.setOpaque(false);

        searchTypeCombo = UIComponents.styledComboBox();
        searchTypeCombo.addItem(SEARCH_ALL); searchTypeCombo.addItem(SEARCH_ID);
        searchTypeCombo.addItem(SEARCH_CUSTOMER); searchTypeCombo.addItem(SEARCH_ROOM); searchTypeCombo.addItem(SEARCH_CUST_ID);
        searchTypeCombo.setPreferredSize(new Dimension(148, 34));
        searchTypeCombo.addActionListener(e -> updateSearchPlaceholder());

        searchField = UIComponents.styledTextField("Tim tat ca...");
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.addActionListener(e -> loadData());

        JButton searchBtn  = UIComponents.primaryButton("Tim");
        JButton refreshBtn = UIComponents.ghostButton("Lam moi");
        searchBtn.setPreferredSize(new Dimension(70, 34));
        refreshBtn.setPreferredSize(new Dimension(80, 34));
        searchBtn.addActionListener(e  -> loadData());
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadData(); });

        searchRow.add(searchTypeCombo); searchRow.add(searchField); searchRow.add(searchBtn); searchRow.add(refreshBtn);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actionRow.setOpaque(false);

        JButton createBtn = UIComponents.successButton("+ Tao hoa don");
        JButton payBtn    = UIComponents.primaryButton("Thanh toan");
        JButton detailBtn = UIComponents.primaryButton("Chi tiet");
        JButton pdfBtn    = UIComponents.ghostButton("Xuat PDF");

        createBtn.addActionListener(e -> showCreateInvoiceDialog());
        payBtn.addActionListener(e    -> showPaymentDialog());
        detailBtn.addActionListener(e -> showInvoiceDetail());
        pdfBtn.addActionListener(e    -> PdfExporter.exportTableToPdf(table, "DANH SACH HOA DON"));

        actionRow.add(createBtn); actionRow.add(payBtn); actionRow.add(detailBtn);
        actionRow.add(Box.createHorizontalStrut(12)); actionRow.add(pdfBtn);

        toolbar.add(searchRow,  BorderLayout.NORTH);
        toolbar.add(actionRow,  BorderLayout.SOUTH);
        return toolbar;
    }

    private void updateSearchPlaceholder() {
        String hint = switch ((String) searchTypeCombo.getSelectedItem()) {
            case "Ma hoa don"    -> "Nhap ma hoa don...";
            case "Ten khach hang"-> "Nhap ten khach hang...";
            case "So phong"      -> "Nhap so phong...";
            case "Ma khach hang" -> "Nhap ma khach hang...";
            default              -> "Tim tat ca...";
        };
        searchField.putClientProperty("JTextField.placeholderText", hint);
        searchField.repaint();
    }

    public void loadData() {
        tableModel.setRowCount(0);
        String kw   = searchField.getText().trim();
        String type = (String) searchTypeCombo.getSelectedItem();
        List<Invoice> list;
        if (kw.isEmpty() || SEARCH_ALL.equals(type)) {
            list = invoiceCtrl.getAll();
        } else {
            list = switch (type) {
                case "Ma hoa don"    -> { try { yield invoiceCtrl.searchByInvoiceId(Integer.parseInt(kw)); } catch (NumberFormatException e) { showWarning("Ma hoa don phai la so nguyen!"); yield List.of(); } }
                case "Ten khach hang"-> invoiceCtrl.searchByCustomerName(kw);
                case "So phong"      -> invoiceCtrl.searchByRoomNumber(kw);
                case "Ma khach hang" -> { try { yield invoiceCtrl.searchByCustomerId(Integer.parseInt(kw)); } catch (NumberFormatException e) { showWarning("Ma khach hang phai la so nguyen!"); yield List.of(); } }
                default              -> invoiceCtrl.search(kw);
            };
        }
        for (Invoice inv : list) {
            Booking b = inv.getBooking();
            tableModel.addRow(new Object[]{
                    inv.getInvoiceId(), b.getBookingId(), b.getCustomer().getFullName(), b.getRoom().getRoomNumber(),
                    formatMoney(inv.getTotalRoomPrice()), formatMoney(inv.getTotalServicePrice()), formatMoney(inv.getTotalAmount()),
                    inv.getCreatedAt() != null ? inv.getCreatedAt().toString().replace("T", " ").substring(0, 16) : "—",
                    inv.getPaymentStatus().name()
            });
        }
    }

    private String formatMoney(BigDecimal amount) { return amount == null ? "0 d" : String.format("%,.0f d", amount); }
    private void showWarning(String msg) { JOptionPane.showMessageDialog(this, msg, "Canh bao", JOptionPane.WARNING_MESSAGE); }

    private void showCreateInvoiceDialog() {
        List<Booking> bookings = bookingCtrl.getAllBookings().stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.checked_out)
                .filter(b -> invoiceCtrl.findByBooking(b.getBookingId()) == null)
                .toList();
        if (bookings.isEmpty()) { JOptionPane.showMessageDialog(this, "Khong co dat phong nao co the xuat hoa don!"); return; }

        JComboBox<Booking> bookingCombo = UIComponents.styledComboBox();
        bookings.forEach(bookingCombo::addItem);
        bookingCombo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Booking b) setText("Booking #" + b.getBookingId() + " - " + b.getCustomer().getFullName() + " - Phong " + b.getRoom().getRoomNumber());
                return this;
            }
        });
        JComboBox<Employee> empCombo = UIComponents.styledComboBox();
        employeeCtrl.getActive().forEach(empCombo::addItem);
        JPanel panel = new JPanel(new GridLayout(4, 1, 6, 6));
        panel.add(new JLabel("Chon dat phong:")); panel.add(bookingCombo);
        panel.add(new JLabel("Nhan vien xuat hoa don:")); panel.add(empCombo);
        if (JOptionPane.showConfirmDialog(this, panel, "Tao hoa don", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                Booking booking = (Booking) bookingCombo.getSelectedItem();
                Invoice invoice = invoiceCtrl.createInvoice(booking, (Employee) empCombo.getSelectedItem());
                loadData();
                JOptionPane.showMessageDialog(this,
                        "Hoa don #" + invoice.getInvoiceId() + " da duoc tao!\n" +
                                "Tong tien phong: " + formatMoney(invoice.getTotalRoomPrice()) + "\n" +
                                "Tong dich vu:    " + formatMoney(invoice.getTotalServicePrice()) + "\n" +
                                "Tong cong:       " + formatMoney(invoice.getTotalAmount()),
                        "Tao hoa don thanh cong", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void showPaymentDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon hoa don!"); return; }
        int invoiceId = (int) tableModel.getValueAt(row, 0);
        Invoice invoice = invoiceCtrl.getAll().stream().filter(i -> i.getInvoiceId() == invoiceId).findFirst().orElse(null);
        if (invoice == null) return;
        if (invoice.getPaymentStatus() == Invoice.PaymentStatus.paid) { JOptionPane.showMessageDialog(this, "Hoa don nay da duoc thanh toan day du!"); return; }

        JComboBox<Payment.PaymentMethod> methodCombo = UIComponents.styledComboBox();
        for (Payment.PaymentMethod m : Payment.PaymentMethod.values()) methodCombo.addItem(m);
        JTextField amountField = UIComponents.styledTextField("So tien thanh toan");
        amountField.setText(invoice.getTotalAmount().toPlainString());
        JTextField txField = UIComponents.styledTextField("Ma giao dich (neu co)");
        JPanel panel = new JPanel(new GridLayout(7, 1, 4, 4));
        panel.add(new JLabel("Hoa don #" + invoice.getInvoiceId()));
        panel.add(new JLabel("Tong cong: " + formatMoney(invoice.getTotalAmount())));
        panel.add(new JLabel("Hinh thuc thanh toan:")); panel.add(methodCombo);
        panel.add(new JLabel("So tien:")); panel.add(amountField); panel.add(txField);
        if (JOptionPane.showConfirmDialog(this, panel, "Thanh toan hoa don", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                Payment.PaymentMethod method = (Payment.PaymentMethod) methodCombo.getSelectedItem();
                Payment payment = invoiceCtrl.processPayment(invoice, method, amount);
                if (!txField.getText().isBlank()) payment.setTransactionNo(txField.getText().trim());
                loadData();
                JOptionPane.showMessageDialog(this, "Thanh toan " + formatMoney(amount) + " thanh cong!\nPhuong thuc: " + method.name(), "Thanh toan thanh cong", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "So tien khong hop le!", "Loi", JOptionPane.ERROR_MESSAGE); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void showInvoiceDetail() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon hoa don!"); return; }
        int invoiceId = (int) tableModel.getValueAt(row, 0);
        Invoice inv = invoiceCtrl.getAll().stream().filter(i -> i.getInvoiceId() == invoiceId).findFirst().orElse(null);
        if (inv == null) return;
        InvoiceDetailDialog dialog = new InvoiceDetailDialog((Frame) SwingUtilities.getWindowAncestor(this), inv, serviceCtrl, invoiceCtrl);
        dialog.setVisible(true);
    }
}