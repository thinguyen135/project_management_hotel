package org.example.hotel.service.Impl;

import org.example.hotel.model.dao.InvoiceDAO;
import org.example.hotel.model.dao.PaymentDAO;
import org.example.hotel.model.dao.ServiceUsageDAO;
import org.example.hotel.model.entity.*;
import org.example.hotel.service.InvoiceService;
import org.example.hotel.util.PdfExporter;

import java.math.BigDecimal;
import java.util.List;

public class InvoiceServiceImpl implements InvoiceService {

    // Dùng Singleton thay vì new
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final ServiceUsageDAO usageDAO = new ServiceUsageDAO();
    private final BookingServiceImpl bookingService = new BookingServiceImpl();

    @Override
    public Invoice createInvoice(Booking booking, Employee employee) {
        // Kiểm tra hóa đơn đã tồn tại chưa
        Invoice existing = invoiceDAO.findByBookingId(booking.getBookingId());
        if (existing != null) {
            throw new IllegalStateException(
                    "Booking #" + booking.getBookingId() + " đã có hóa đơn #" + existing.getInvoiceId() + "!");
        }

        BigDecimal roomCost = bookingService.calculateRoomCost(booking);

        List<ServiceUsage> usages = usageDAO.findByBooking(booking.getBookingId());
        BigDecimal serviceCost = usages.stream()
                .map(u -> u.getService().getPrice().multiply(BigDecimal.valueOf(u.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Invoice invoice = new Invoice(booking, roomCost, serviceCost);
        invoice.setEmployee(employee);
        invoiceDAO.save(invoice);
        return invoice;
    }

    @Override
    public Payment processPayment(Invoice invoice, Payment.PaymentMethod method, BigDecimal amount) {
        Payment payment = new Payment(invoice, method, amount);
        paymentDAO.save(payment);

        List<Payment> payments = paymentDAO.findByInvoice(invoice.getInvoiceId());
        BigDecimal totalPaid = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalPaid.compareTo(invoice.getTotalAmount()) >= 0)
            invoice.setPaymentStatus(Invoice.PaymentStatus.paid);
        else
            invoice.setPaymentStatus(Invoice.PaymentStatus.partially_paid);
        invoiceDAO.update(invoice);

        return payment;
    }

    @Override
    public List<Invoice> getAllInvoices() {
        return invoiceDAO.findAll();
    }

    @Override
    public Invoice findByBookingId(int bookingId) {
        return invoiceDAO.findByBookingId(bookingId);
    }

    @Override
    public void exportInvoiceToPdf(Invoice invoice) {
        List<ServiceUsage> usages = usageDAO.findByBooking(invoice.getBooking().getBookingId());
        PdfExporter.exportInvoiceToPdf(invoice, usages);
    }

    // ── Search methods ─────────────────────────────────────────────────

    @Override
    public List<Invoice> searchInvoices(String keyword) {
        return invoiceDAO.search(keyword);
    }

    @Override
    public List<Invoice> searchByCustomerName(String name) {
        return invoiceDAO.searchByCustomerName(name);
    }

    @Override
    public List<Invoice> searchByCustomerId(int customerId) {
        return invoiceDAO.searchByCustomerId(customerId);
    }

    @Override
    public List<Invoice> searchByRoomNumber(String roomNumber) {
        return invoiceDAO.searchByRoomNumber(roomNumber);
    }

    @Override
    public List<Invoice> searchByInvoiceId(int invoiceId) {
        return invoiceDAO.searchByInvoiceId(invoiceId);
    }
}