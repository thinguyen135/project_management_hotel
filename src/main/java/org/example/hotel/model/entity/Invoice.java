package org.example.hotel.model.entity;


import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Invoices")
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    private Integer invoiceId;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @Column(name = "total_room_price")
    private BigDecimal totalRoomPrice = BigDecimal.ZERO;

    @Column(name = "total_service_price")
    private BigDecimal totalServicePrice = BigDecimal.ZERO;

    // Computed in Java (Hibernate không hỗ trợ generated column tốt)
    @Transient
    public BigDecimal getTotalAmount() {
        return totalRoomPrice.add(totalServicePrice);
    }

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus = PaymentStatus.unpaid;

    public enum PaymentStatus { unpaid, paid, partially_paid }

    public Invoice() {}

    public Invoice(Booking booking, BigDecimal totalRoomPrice, BigDecimal totalServicePrice) {
        this.booking = booking;
        this.totalRoomPrice = totalRoomPrice;
        this.totalServicePrice = totalServicePrice;
        this.createdAt = LocalDateTime.now();
    }

    public Integer getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Integer invoiceId) { this.invoiceId = invoiceId; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }
    public BigDecimal getTotalRoomPrice() { return totalRoomPrice; }
    public void setTotalRoomPrice(BigDecimal totalRoomPrice) { this.totalRoomPrice = totalRoomPrice; }
    public BigDecimal getTotalServicePrice() { return totalServicePrice; }
    public void setTotalServicePrice(BigDecimal totalServicePrice) { this.totalServicePrice = totalServicePrice; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
}
