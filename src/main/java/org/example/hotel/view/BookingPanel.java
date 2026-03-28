package org.example.hotel.view;

import org.example.hotel.controller.*;
import org.example.hotel.model.entity.Booking;
import org.example.hotel.model.entity.Room;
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

public class BookingPanel extends JPanel {
    private final BookingController  bookingCtrl;
    private final CustomerController customerCtrl;
    private final RoomController     roomCtrl;
    private final EmployeeController employeeCtrl;

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private JComboBox<String> searchTypeCombo;
    private JComboBox<String> statusFilter;

    private static final String S_ALL     = "Tat ca";
    private static final String S_BOOK_ID = "Ma dat phong";
    private static final String S_CUST    = "Ten khach hang";
    private static final String S_CUST_ID = "Ma khach hang";
    private static final String S_ROOM    = "So phong";

    public BookingPanel(BookingController bookingCtrl, CustomerController customerCtrl,
                        RoomController roomCtrl, EmployeeController employeeCtrl) {
        this.bookingCtrl  = bookingCtrl;
        this.customerCtrl = customerCtrl;
        this.roomCtrl     = roomCtrl;
        this.employeeCtrl = employeeCtrl;
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(UIComponents.headerPanel("Dat phong", "Quan ly toan bo dat phong"), BorderLayout.NORTH);
        northPanel.add(buildToolbar(), BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Khach hang", "Phong", "Loai phong",
                "Check-in", "Check-out", "Ngay dat", "Trang thai", "Nhan vien"};
        table      = UIComponents.styledTable(cols);
        tableModel = (DefaultTableModel) table.getModel();

        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                                                                     boolean sel, boolean foc, int r, int c) {
                JLabel lbl = new JLabel(v != null ? v.toString() : "", SwingConstants.CENTER);
                lbl.setFont(AppTheme.FONT_SMALL); lbl.setOpaque(true);
                if (!sel) {
                    switch (v != null ? v.toString() : "") {
                        case "booked"      -> { lbl.setBackground(new Color(0xDBE9FF)); lbl.setForeground(AppTheme.PRIMARY); }
                        case "checked_in"  -> { lbl.setBackground(new Color(0xD3F9D8)); lbl.setForeground(AppTheme.SUCCESS); }
                        case "checked_out" -> { lbl.setBackground(new Color(0xF1F3F5)); lbl.setForeground(AppTheme.TEXT_SECONDARY); }
                        case "cancelled"   -> { lbl.setBackground(new Color(0xFFE3E3)); lbl.setForeground(AppTheme.DANGER); }
                        default            -> { lbl.setBackground(Color.WHITE); lbl.setForeground(AppTheme.TEXT_PRIMARY); }
                    }
                } else { lbl.setBackground(AppTheme.TABLE_SELECT_BG); lbl.setForeground(AppTheme.TABLE_SELECT_FG); }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        });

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
        searchTypeCombo.addItem(S_ALL); searchTypeCombo.addItem(S_BOOK_ID);
        searchTypeCombo.addItem(S_CUST); searchTypeCombo.addItem(S_CUST_ID); searchTypeCombo.addItem(S_ROOM);
        searchTypeCombo.setPreferredSize(new Dimension(148, 34));
        searchTypeCombo.addActionListener(e -> updatePlaceholder());

        searchField = UIComponents.styledTextField("Tim tat ca...");
        searchField.setPreferredSize(new Dimension(220, 34));
        searchField.addActionListener(e -> loadData());

        statusFilter = UIComponents.styledComboBox();
        statusFilter.addItem("Tat ca trang thai"); statusFilter.addItem("booked");
        statusFilter.addItem("checked_in"); statusFilter.addItem("checked_out"); statusFilter.addItem("cancelled");
        statusFilter.setPreferredSize(new Dimension(155, 34));
        statusFilter.addActionListener(e -> loadData());

        JButton searchBtn  = UIComponents.primaryButton("Tim");
        JButton refreshBtn = UIComponents.ghostButton("Lam moi");
        searchBtn.setPreferredSize(new Dimension(70, 34));
        refreshBtn.setPreferredSize(new Dimension(80, 34));
        searchBtn.addActionListener(e  -> loadData());
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadData(); });

        searchRow.add(searchTypeCombo); searchRow.add(searchField); searchRow.add(searchBtn);
        searchRow.add(new JLabel("  Trang thai:")); searchRow.add(statusFilter); searchRow.add(refreshBtn);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actionRow.setOpaque(false);

        JButton addBtn      = UIComponents.successButton("+ Dat phong");
        JButton checkInBtn  = UIComponents.primaryButton("Check In");
        JButton checkOutBtn = UIComponents.primaryButton("Check Out");
        JButton cancelBtn   = UIComponents.dangerButton("Huy dat");
        JButton deleteBtn   = UIComponents.dangerButton("Xoa lich su");
        JButton pdfBtn      = UIComponents.ghostButton("Xuat PDF");

        addBtn.addActionListener(e      -> showBookingDialog());
        checkInBtn.addActionListener(e  -> doCheckIn());
        checkOutBtn.addActionListener(e -> doCheckOut());
        cancelBtn.addActionListener(e   -> doCancel());
        deleteBtn.addActionListener(e   -> deleteHistory());
        pdfBtn.addActionListener(e      -> PdfExporter.exportTableToPdf(table, "DANH SACH DAT PHONG"));

        actionRow.add(addBtn); actionRow.add(checkInBtn); actionRow.add(checkOutBtn);
        actionRow.add(cancelBtn); actionRow.add(deleteBtn);
        actionRow.add(Box.createHorizontalStrut(12)); actionRow.add(pdfBtn);

        toolbar.add(searchRow,  BorderLayout.NORTH);
        toolbar.add(actionRow,  BorderLayout.SOUTH);
        return toolbar;
    }

    private void updatePlaceholder() {
        String hint = switch ((String) searchTypeCombo.getSelectedItem()) {
            case "Ma dat phong"  -> "Nhap ma dat phong...";
            case "Ten khach hang"-> "Nhap ten khach hang...";
            case "Ma khach hang" -> "Nhap ma khach hang...";
            case "So phong"      -> "Nhap so phong...";
            default              -> "Tim tat ca...";
        };
        searchField.putClientProperty("JTextField.placeholderText", hint);
        searchField.repaint();
    }

    public void loadData() {
        tableModel.setRowCount(0);
        String kw     = searchField != null ? searchField.getText().trim() : "";
        String type   = searchTypeCombo != null ? (String) searchTypeCombo.getSelectedItem() : S_ALL;
        String status = statusFilter != null ? (String) statusFilter.getSelectedItem() : "Tat ca trang thai";

        List<Booking> list;
        if (kw.isEmpty() || S_ALL.equals(type)) {
            list = bookingCtrl.getAllBookings();
        } else {
            list = switch (type) {
                case "Ma dat phong" -> { try { yield bookingCtrl.searchByBookingId(Integer.parseInt(kw)); } catch (NumberFormatException e) { warn("Ma dat phong phai la so!"); yield List.of(); } }
                case "Ten khach hang" -> bookingCtrl.searchByCustomerName(kw);
                case "Ma khach hang" -> { try { yield bookingCtrl.searchByCustomerId(Integer.parseInt(kw)); } catch (NumberFormatException e) { warn("Ma khach hang phai la so!"); yield List.of(); } }
                case "So phong" -> bookingCtrl.searchByRoomNumber(kw);
                default         -> bookingCtrl.getAllBookings();
            };
        }
        if (!"Tat ca trang thai".equals(status)) {
            final String s = status;
            list = list.stream().filter(b -> b.getStatus().name().equals(s)).collect(Collectors.toList());
        }
        for (Booking b : list) {
            tableModel.addRow(new Object[]{
                    b.getBookingId(), b.getCustomer().getFullName(),
                    b.getRoom().getRoomNumber(), b.getRoom().getRoomType().getTypeName(),
                    b.getCheckIn().toString().replace("T", " "),
                    b.getCheckOut().toString().replace("T", " "),
                    b.getBookingDate() != null ? b.getBookingDate().toString().replace("T", " ") : "",
                    b.getStatus().name(),
                    b.getEmployee() != null ? b.getEmployee().getFullName() : "—"
            });
        }
    }

    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg, "Canh bao", JOptionPane.WARNING_MESSAGE); }

    private void showBookingDialog() {
        BookingDialog dialog = new BookingDialog((Frame) SwingUtilities.getWindowAncestor(this), customerCtrl, roomCtrl, employeeCtrl);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try { bookingCtrl.createBooking(dialog.getCustomer(), dialog.getRoom(), dialog.getCheckIn(), dialog.getCheckOut(), dialog.getEmployee()); loadData(); JOptionPane.showMessageDialog(this, "Dat phong thanh cong!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private Booking getSelectedBooking() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon mot dat phong!"); return null; }
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        return bookingCtrl.getAllBookings().stream().filter(b -> b.getBookingId() == id).findFirst().orElse(null);
    }

    private void doCheckIn() {
        Booking b = getSelectedBooking(); if (b == null) return;
        if (b.getStatus() != Booking.BookingStatus.booked) { JOptionPane.showMessageDialog(this, "Chi co the check-in khi trang thai la 'booked'!"); return; }
        bookingCtrl.checkIn(b); loadData();
        JOptionPane.showMessageDialog(this, "Check-in thanh cong phong " + b.getRoom().getRoomNumber());
    }

    private void doCheckOut() {
        Booking b = getSelectedBooking(); if (b == null) return;
        if (b.getStatus() != Booking.BookingStatus.checked_in) { JOptionPane.showMessageDialog(this, "Chi co the check-out khi da check-in!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Xac nhan check-out phong " + b.getRoom().getRoomNumber() + "?", "Check-out", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            bookingCtrl.checkOut(b); loadData(); JOptionPane.showMessageDialog(this, "Check-out thanh cong!");
        }
    }

    private void doCancel() {
        Booking b = getSelectedBooking(); if (b == null) return;
        if (b.getStatus() == Booking.BookingStatus.checked_out || b.getStatus() == Booking.BookingStatus.cancelled) { JOptionPane.showMessageDialog(this, "Khong the huy dat phong nay!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Xac nhan huy dat phong nay?", "Huy dat phong", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            bookingCtrl.cancelBooking(b); loadData(); JOptionPane.showMessageDialog(this, "Da huy dat phong.");
        }
    }

    private void deleteHistory() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon dat phong can xoa lich su!", "Chua chon", JOptionPane.WARNING_MESSAGE); return; }
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        Booking booking = bookingCtrl.findById(id); if (booking == null) return;
        Booking.BookingStatus status = booking.getStatus();
        if (status != Booking.BookingStatus.checked_out && status != Booking.BookingStatus.cancelled) {
            JOptionPane.showMessageDialog(this, "Chi co the xoa lich su dat phong co trang thai: checked_out hoac cancelled.", "Khong the xoa", JOptionPane.WARNING_MESSAGE); return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xac nhan xoa lich su dat phong #" + booking.getBookingId() + "\n" +
                        "Khach hang: " + booking.getCustomer().getFullName() + "\n" +
                        "Phong: " + booking.getRoom().getRoomNumber() + "\n\n" +
                        "Thao tac nay se xoa vinh vien va khong the hoan tac!\n" +
                        "Bao gom: dat phong, hoa don, thanh toan va danh gia lien quan.",
                "Xoa lich su dat phong", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try { bookingCtrl.deleteWithHistory(booking); loadData(); JOptionPane.showMessageDialog(this, "Da xoa lich su dat phong #" + id + " thanh cong!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
    }
}