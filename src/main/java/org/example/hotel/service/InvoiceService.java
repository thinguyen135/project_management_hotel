package org.example.hotel.service;

import org.example.hotel.model.entity.*;
import java.math.BigDecimal;
import java.util.List;

public interface InvoiceService {
    Invoice createInvoice(Booking booking, Employee employee);

    Payment processPayment(Invoice invoice, Payment.PaymentMethod method, BigDecimal amount);

    List<Invoice> getAllInvoices();

    Invoice findByBookingId(int bookingId);

    void exportInvoiceToPdf(Invoice invoice);

    /**
     * Tìm kiếm hóa đơn theo từ khóa.
     * - keyword là số nguyên → tìm theo invoiceId hoặc customerId
     * - keyword là chữ       → tìm theo tên khách hàng hoặc số phòng
     * - keyword trống / null  → trả về tất cả
     */
    List<Invoice> searchInvoices(String keyword);

    /** Tìm theo tên khách hàng (LIKE) */
    List<Invoice> searchByCustomerName(String name);

    /** Tìm theo ID khách hàng */
    List<Invoice> searchByCustomerId(int customerId);

    /** Tìm theo số phòng (LIKE) */
    List<Invoice> searchByRoomNumber(String roomNumber);

    /** Tìm theo ID hóa đơn */
    List<Invoice> searchByInvoiceId(int invoiceId);
}