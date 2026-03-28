package org.example.hotel.util;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.time.Duration;
import java.util.List;
import org.example.hotel.model.entity.*;

public class PdfExporter {
    public static void exportTableToPdf(JTable table, String title) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu file PDF");
        fileChooser.setSelectedFile(new java.io.File(title.replace(" ", "_") + ".pdf"));

        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getAbsolutePath().toLowerCase().endsWith(".pdf")) {
                fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".pdf");
            }

            try {
                Document document = new Document(PageSize.A4.rotate());
                PdfWriter.getInstance(document, new FileOutputStream(fileToSave));
                document.open();

                // Font support for Vietnamese
                BaseFont bf = BaseFont.createFont("c:\\windows\\fonts\\arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                Font titleFont = new Font(bf, 18, Font.BOLD);
                Font headerFont = new Font(bf, 12, Font.BOLD);
                Font bodyFont = new Font(bf, 10, Font.NORMAL);

                // Add Title
                Paragraph pTitle = new Paragraph(title, titleFont);
                pTitle.setAlignment(Element.ALIGN_CENTER);
                pTitle.setSpacingAfter(20);
                document.add(pTitle);

                // Add Export Date
                String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
                Paragraph pDate = new Paragraph("Ngày xuất: " + date, bodyFont);
                pDate.setAlignment(Element.ALIGN_RIGHT);
                pDate.setSpacingAfter(10);
                document.add(pDate);

                // Create Table
                TableModel model = table.getModel();
                PdfPTable pdfTable = new PdfPTable(model.getColumnCount());
                pdfTable.setWidthPercentage(100);

                // Add Headers
                for (int i = 0; i < model.getColumnCount(); i++) {
                    PdfPCell cell = new PdfPCell(new Phrase(model.getColumnName(i), headerFont));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setBackgroundColor(new java.awt.Color(230, 230, 230));
                    cell.setPadding(8);
                    pdfTable.addCell(cell);
                }

                // Add Rows
                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < model.getColumnCount(); j++) {
                        Object val = model.getValueAt(i, j);
                        PdfPCell cell = new PdfPCell(new Phrase(val != null ? val.toString() : "", bodyFont));
                        cell.setPadding(6);
                        pdfTable.addCell(cell);
                    }
                }

                document.add(pdfTable);
                document.close();

                JOptionPane.showMessageDialog(null, "✅ Xuất file PDF thành công!\n" + fileToSave.getAbsolutePath());

                // Open file automatically
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(fileToSave);
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "❌ Lỗi khi xuất PDF: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    public static void exportInvoiceToPdf(Invoice invoice, List<ServiceUsage> usages) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu hóa đơn PDF");
        fileChooser.setSelectedFile(new java.io.File("HoaDon_" + invoice.getInvoiceId() + ".pdf"));

        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getAbsolutePath().toLowerCase().endsWith(".pdf")) {
                fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".pdf");
            }

            try {
                Document document = new Document(PageSize.A4);
                PdfWriter.getInstance(document, new FileOutputStream(fileToSave));
                document.open();

                // Font support for Vietnamese
                BaseFont bf = BaseFont.createFont("c:\\windows\\fonts\\arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                Font titleFont = new Font(bf, 22, Font.BOLD, new java.awt.Color(0x3B82F6));
                Font headerFont = new Font(bf, 12, Font.BOLD);
                Font bodyFont = new Font(bf, 11, Font.NORMAL);
                Font boldFont = new Font(bf, 11, Font.BOLD);
                Font smallFont = new Font(bf, 9, Font.NORMAL);

                // --- Hotel Header ---
                Paragraph hotelName = new Paragraph("HOTEL PRO MANAGEMENT", titleFont);
                hotelName.setAlignment(Element.ALIGN_CENTER);
                document.add(hotelName);

                Paragraph hotelInfo = new Paragraph("Địa chỉ: 123 Đường ABC, Quận 1, TP. Hồ Chí Minh\nHotline: 0123 456 789", smallFont);
                hotelInfo.setAlignment(Element.ALIGN_CENTER);
                hotelInfo.setSpacingAfter(20);
                document.add(hotelInfo);

                document.add(new Paragraph(new Phrase("______________________________________________________________________________")));
                document.add(new Paragraph("\n"));

                // --- Invoice Title ---
                Paragraph pTitle = new Paragraph("HÓA ĐƠN THANH TOÁN", new Font(bf, 18, Font.BOLD));
                pTitle.setAlignment(Element.ALIGN_CENTER);
                pTitle.setSpacingAfter(20);
                document.add(pTitle);

                // --- Customer Info ---
                Booking b = invoice.getBooking();
                PdfPTable infoTable = new PdfPTable(2);
                infoTable.setWidthPercentage(100);
                infoTable.setSpacingAfter(20);
                infoTable.getDefaultCell().setBorder(Rectangle.NO_BORDER);

                infoTable.addCell(new Phrase("Số hóa đơn: #" + invoice.getInvoiceId(), boldFont));
                infoTable.addCell(new Phrase("Ngày tạo: " + invoice.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), bodyFont));
                
                infoTable.addCell(new Phrase("Khách hàng: " + b.getCustomer().getFullName(), bodyFont));
                infoTable.addCell(new Phrase("Phòng: " + b.getRoom().getRoomNumber() + " (" + b.getRoom().getRoomType().getTypeName() + ")", bodyFont));
                
                infoTable.addCell(new Phrase("Ngày đến: " + b.getCheckIn().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), bodyFont));
                infoTable.addCell(new Phrase("Ngày đi: " + b.getCheckOut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), bodyFont));
                
                long nights = Math.max(1, Duration.between(b.getCheckIn(), b.getCheckOut()).toDays());
                infoTable.addCell(new Phrase("Số đêm: " + nights, bodyFont));
                infoTable.addCell(new Phrase("Giá/đêm: " + formatMoney(b.getRoom().getRoomType().getPricePerNight()), bodyFont));

                document.add(infoTable);

                // --- Service Table ---
                document.add(new Paragraph("CHI TIẾT DỊCH VỤ\n", headerFont));
                PdfPTable svcTable = new PdfPTable(new float[]{3, 1, 2, 1, 2});
                svcTable.setWidthPercentage(100);
                svcTable.setSpacingBefore(10);
                svcTable.setSpacingAfter(20);

                String[] headers = {"Dịch vụ", "Đơn vị", "Đơn giá", "SL", "Thành tiền"};
                for (String h : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                    cell.setBackgroundColor(new java.awt.Color(243, 244, 246));
                    cell.setPadding(8);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    svcTable.addCell(cell);
                }

                // Tiền phòng là dịch vụ đầu tiên
                svcTable.addCell(new Phrase("Tiền thuê phòng (" + nights + " đêm)", bodyFont));
                svcTable.addCell(new Phrase("Đêm", bodyFont));
                svcTable.addCell(new Phrase(formatMoney(b.getRoom().getRoomType().getPricePerNight()), bodyFont));
                svcTable.addCell(new Phrase(String.valueOf(nights), bodyFont));
                svcTable.addCell(new Phrase(formatMoney(invoice.getTotalRoomPrice()), boldFont));

                for (ServiceUsage u : usages) {
                    java.math.BigDecimal subtotal = u.getService().getPrice().multiply(java.math.BigDecimal.valueOf(u.getQuantity()));
                    svcTable.addCell(new Phrase(u.getService().getServiceName(), bodyFont));
                    svcTable.addCell(new Phrase(u.getService().getUnit(), bodyFont));
                    svcTable.addCell(new Phrase(formatMoney(u.getService().getPrice()), bodyFont));
                    svcTable.addCell(new Phrase(String.valueOf(u.getQuantity()), bodyFont));
                    svcTable.addCell(new Phrase(formatMoney(subtotal), bodyFont));
                }

                document.add(svcTable);

                // --- Summary ---
                PdfPTable summary = new PdfPTable(2);
                summary.setWidthPercentage(40);
                summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
                summary.getDefaultCell().setBorder(Rectangle.NO_BORDER);
                summary.getDefaultCell().setPadding(4);

                summary.addCell(new Phrase("Tiền phòng:", bodyFont));
                summary.addCell(new Phrase(formatMoney(invoice.getTotalRoomPrice()), bodyFont));
                
                summary.addCell(new Phrase("Tiền dịch vụ:", bodyFont));
                summary.addCell(new Phrase(formatMoney(invoice.getTotalServicePrice()), bodyFont));
                
                PdfPCell totalLabel = new PdfPCell(new Phrase("TỔNG CỘNG:", boldFont));
                totalLabel.setBorder(Rectangle.TOP);
                totalLabel.setPaddingTop(10);
                summary.addCell(totalLabel);

                PdfPCell totalVal = new PdfPCell(new Phrase(formatMoney(invoice.getTotalAmount()), boldFont));
                totalVal.setBorder(Rectangle.TOP);
                totalVal.setPaddingTop(10);
                summary.addCell(totalVal);

                document.add(summary);

                // --- Footer ---
                document.add(new Paragraph("\n\n\n"));
                PdfPTable footer = new PdfPTable(2);
                footer.setWidthPercentage(100);
                footer.getDefaultCell().setBorder(com.lowagie.text.Rectangle.NO_BORDER);
                
                PdfPCell customerSign = new PdfPCell(new Phrase("Khách hàng\n(Ký và ghi rõ họ tên)", bodyFont));
                customerSign.setHorizontalAlignment(Element.ALIGN_CENTER);
                customerSign.setBorder(com.lowagie.text.Rectangle.NO_BORDER);
                footer.addCell(customerSign);

                PdfPCell staffSign = new PdfPCell(new Phrase("Nhân viên lập biểu\n(Ký và ghi rõ họ tên)", bodyFont));
                staffSign.setHorizontalAlignment(Element.ALIGN_CENTER);
                staffSign.setBorder(com.lowagie.text.Rectangle.NO_BORDER);
                footer.addCell(staffSign);

                document.add(footer);

                document.close();

                JOptionPane.showMessageDialog(null, "✅ Xuất hóa đơn PDF thành công!");

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(fileToSave);
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "❌ Lỗi khi xuất PDF: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private static String formatMoney(java.math.BigDecimal amount) {
        if (amount == null) return "0 ₫";
        return String.format("%,.0f ₫", amount);
    }
}
