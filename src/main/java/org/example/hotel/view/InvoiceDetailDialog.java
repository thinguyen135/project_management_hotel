package org.example.hotel.view;


import org.example.hotel.controller.InvoiceController;
import org.example.hotel.controller.ServiceController;
import org.example.hotel.model.entity.Booking;
import org.example.hotel.model.entity.Invoice;
import org.example.hotel.model.entity.ServiceUsage;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

public class InvoiceDetailDialog extends JDialog {
    private final ServiceController serviceCtrl;
    private final InvoiceController invoiceCtrl;

    public InvoiceDetailDialog(Frame parent, Invoice invoice, ServiceController serviceCtrl, InvoiceController invoiceCtrl) {
        super(parent, "Chi tiết hóa đơn #" + invoice.getInvoiceId(), true);
        this.serviceCtrl = serviceCtrl;
        this.invoiceCtrl = invoiceCtrl;
        buildUI(invoice);
        pack();
        setMinimumSize(new Dimension(580, 500));
        setLocationRelativeTo(parent);
    }

    private void buildUI(Invoice invoice) {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBorder(new EmptyBorder(24, 24, 20, 24));
        main.setBackground(AppTheme.BG_CARD);

        // --- Header ---
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        headerPanel.setOpaque(false);
        JLabel titleLbl = new JLabel("🧾 HÓA ĐƠN #" + invoice.getInvoiceId());
        titleLbl.setFont(AppTheme.FONT_TITLE);
        titleLbl.setForeground(AppTheme.PRIMARY);
        String statusStr = invoice.getPaymentStatus().name();
        Color statusColor = switch (invoice.getPaymentStatus()) {
            case paid -> AppTheme.SUCCESS;
            case partially_paid -> AppTheme.WARNING;
            default -> AppTheme.DANGER;
        };
        JLabel statusLbl = new JLabel("● " + statusStr.replace("_", " ").toUpperCase());
        statusLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLbl.setForeground(statusColor);
        headerPanel.add(titleLbl);
        headerPanel.add(statusLbl);
        main.add(headerPanel, BorderLayout.NORTH);

        // --- Body ---
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(AppTheme.BG_CARD);

        // Booking info card
        Booking b = invoice.getBooking();
        long nights = Math.max(1, Duration.between(b.getCheckIn(), b.getCheckOut()).toDays());

        JPanel infoCard = new JPanel(new GridLayout(0, 2, 12, 6));
        infoCard.setBackground(AppTheme.PRIMARY_LIGHT);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xBFD7FF), 1, true),
                new EmptyBorder(12, 16, 12, 16)));

        addInfoRow(infoCard, "Khách hàng:",    b.getCustomer().getFullName());
        addInfoRow(infoCard, "Điện thoại:",    b.getCustomer().getPhone());
        addInfoRow(infoCard, "Phòng:",         b.getRoom().getRoomNumber() + " — " + b.getRoom().getRoomType().getTypeName());
        addInfoRow(infoCard, "Check-in:",      b.getCheckIn().toString().replace("T", " "));
        addInfoRow(infoCard, "Check-out:",     b.getCheckOut().toString().replace("T", " "));
        addInfoRow(infoCard, "Số đêm:",        nights + " đêm");
        addInfoRow(infoCard, "Giá/đêm:",       formatMoney(b.getRoom().getRoomType().getPricePerNight()));
        if (invoice.getEmployee() != null)
            addInfoRow(infoCard, "Nhân viên:",  invoice.getEmployee().getFullName());

        body.add(infoCard);
        body.add(Box.createVerticalStrut(12));

        // Services table
        JLabel svcTitle = new JLabel("Dịch vụ đã sử dụng");
        svcTitle.setFont(AppTheme.FONT_HEADER);
        svcTitle.setForeground(AppTheme.TEXT_PRIMARY);
        body.add(svcTitle);
        body.add(Box.createVerticalStrut(6));

        String[] cols = {"Dịch vụ", "Đơn vị", "Đơn giá", "Số lượng", "Thành tiền"};
        JTable svcTable = UIComponents.styledTable(cols);
        DefaultTableModel svcModel = (DefaultTableModel) svcTable.getModel();

        List<ServiceUsage> usages = serviceCtrl.getUsageByBooking(b.getBookingId());
        if (usages.isEmpty()) {
            svcModel.addRow(new Object[]{"(Không có dịch vụ)", "—", "—", "—", "—"});
        } else {
            for (ServiceUsage u : usages) {
                BigDecimal subtotal = u.getService().getPrice()
                        .multiply(BigDecimal.valueOf(u.getQuantity()));
                svcModel.addRow(new Object[]{
                        u.getService().getServiceName(),
                        u.getService().getUnit(),
                        formatMoney(u.getService().getPrice()),
                        u.getQuantity(),
                        formatMoney(subtotal)
                });
            }
        }
        svcTable.setPreferredScrollableViewportSize(new Dimension(0, 120));
        body.add(UIComponents.styledScrollPane(svcTable));
        body.add(Box.createVerticalStrut(12));

        // Summary
        JPanel summaryPanel = new JPanel(new GridLayout(0, 2, 8, 4));
        summaryPanel.setOpaque(false);
        summaryPanel.setBorder(new EmptyBorder(0, 0, 0, 0));
        addSummaryRow(summaryPanel, "Tiền phòng:", formatMoney(invoice.getTotalRoomPrice()), false);
        addSummaryRow(summaryPanel, "Tiền dịch vụ:", formatMoney(invoice.getTotalServicePrice()), false);
        JSeparator sep = new JSeparator();
        summaryPanel.add(sep); summaryPanel.add(new JSeparator());
        addSummaryRow(summaryPanel, "TỔNG CỘNG:", formatMoney(invoice.getTotalAmount()), true);
        body.add(summaryPanel);

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(null);
        bodyScroll.getViewport().setBackground(AppTheme.BG_CARD);
        main.add(bodyScroll, BorderLayout.CENTER);

        // Close button
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setBackground(AppTheme.BG_CARD);
        JButton printBtn = UIComponents.primaryButton("🖨 In hóa đơn");
        JButton closeBtn = UIComponents.successButton("✓ Đóng");
        printBtn.addActionListener(e -> {
            invoiceCtrl.exportToPdf(invoice);
        });
        closeBtn.addActionListener(e -> dispose());
        btnRow.add(printBtn);
        btnRow.add(closeBtn);
        main.add(btnRow, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void addInfoRow(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_BODY);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));
        val.setForeground(AppTheme.TEXT_PRIMARY);
        panel.add(lbl);
        panel.add(val);
    }

    private void addSummaryRow(JPanel panel, String label, String value, boolean isBig) {
        JLabel lbl = new JLabel(label);
        JLabel val = new JLabel(value, SwingConstants.RIGHT);
        if (isBig) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lbl.setForeground(AppTheme.PRIMARY);
            val.setFont(new Font("Segoe UI", Font.BOLD, 16));
            val.setForeground(AppTheme.PRIMARY);
        } else {
            lbl.setFont(AppTheme.FONT_BODY);
            lbl.setForeground(AppTheme.TEXT_SECONDARY);
            val.setFont(AppTheme.FONT_BODY);
            val.setForeground(AppTheme.TEXT_PRIMARY);
        }
        panel.add(lbl);
        panel.add(val);
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "0 ₫";
        return String.format("%,.0f ₫", amount);
    }
}