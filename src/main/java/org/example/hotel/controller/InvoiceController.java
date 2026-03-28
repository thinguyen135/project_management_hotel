package org.example.hotel.controller;

import org.example.hotel.model.entity.Booking;
import org.example.hotel.model.entity.Employee;
import org.example.hotel.model.entity.Invoice;
import org.example.hotel.model.entity.Payment;
import org.example.hotel.service.InvoiceService;

import java.math.BigDecimal;
import java.util.List;

public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    public Invoice createInvoice(Booking booking, Employee emp) {
        return service.createInvoice(booking, emp);
    }

    public Payment processPayment(Invoice invoice, Payment.PaymentMethod method, BigDecimal amount) {
        return service.processPayment(invoice, method, amount);
    }

    public List<Invoice> getAll() {
        return service.getAllInvoices();
    }

    public Invoice findByBooking(int bookingId) {
        return service.findByBookingId(bookingId);
    }

    public void exportToPdf(Invoice invoice) {
        service.exportInvoiceToPdf(invoice);
    }

    // ── Search ─────────────────────────────────────────────────────────

    /**
     * Tìm kiếm tổng hợp: số → tìm theo invoiceId/customerId; chữ → tên KH / số phòng.
     */
    public List<Invoice> search(String keyword) {
        return service.searchInvoices(keyword);
    }

    /** Tìm theo tên khách hàng */
    public List<Invoice> searchByCustomerName(String name) {
        return service.searchByCustomerName(name);
    }

    /** Tìm theo ID khách hàng */
    public List<Invoice> searchByCustomerId(int customerId) {
        return service.searchByCustomerId(customerId);
    }

    /** Tìm theo số phòng */
    public List<Invoice> searchByRoomNumber(String roomNumber) {
        return service.searchByRoomNumber(roomNumber);
    }

    /** Tìm theo ID hóa đơn */
    public List<Invoice> searchByInvoiceId(int invoiceId) {
        return service.searchByInvoiceId(invoiceId);
    }
}