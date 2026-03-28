package org.example.hotel.service.Impl;

import org.example.hotel.model.dao.*;
import org.example.hotel.model.entity.*;
import org.example.hotel.service.BookingService;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class BookingServiceImpl implements BookingService {
    private final BookingDAO      bookingDAO  = new BookingDAO();
    private final RoomDAO         roomDAO     = new RoomDAO();
    private final ServiceUsageDAO usageDAO    = new ServiceUsageDAO();
    private final InvoiceDAO      invoiceDAO  = new InvoiceDAO();
    private final PaymentDAO      paymentDAO  = new PaymentDAO();
    private final ReviewDAO       reviewDAO   = new ReviewDAO();

    @Override
    public Booking createBooking(Customer customer, Room room,
                                 LocalDateTime checkIn, LocalDateTime checkOut, Employee employee) {
        if (!checkOut.isAfter(checkIn))
            throw new IllegalArgumentException("Check-out phải sau Check-in!");
        if (!bookingDAO.isRoomAvailable(room.getRoomId(), checkIn, checkOut))
            throw new IllegalArgumentException("Phòng đã được đặt trong khoảng thời gian này!");
        Booking booking = new Booking(customer, room, checkIn, checkOut);
        booking.setEmployee(employee);
        bookingDAO.save(booking);
        room.setStatus(Room.RoomStatus.occupied);
        roomDAO.update(room);
        return booking;
    }

    @Override public Booking findById(int id)      { return bookingDAO.findById(id); }
    @Override public void updateBooking(Booking b) { bookingDAO.update(b); }
    @Override public void deleteBooking(Booking b) { bookingDAO.delete(b); }

    @Override public void checkIn(Booking b)  {
        b.setStatus(Booking.BookingStatus.checked_in);
        bookingDAO.update(b);
    }

    @Override public void checkOut(Booking b) {
        b.setStatus(Booking.BookingStatus.checked_out);
        bookingDAO.update(b);
        b.getRoom().setStatus(Room.RoomStatus.cleaning);
        roomDAO.update(b.getRoom());
    }

    @Override public void cancelBooking(Booking b) {
        b.setStatus(Booking.BookingStatus.cancelled);
        bookingDAO.update(b);
        b.getRoom().setStatus(Room.RoomStatus.available);
        roomDAO.update(b.getRoom());
    }

    /**
     * Xóa booking và toàn bộ dữ liệu liên quan theo đúng thứ tự FK:
     *   1. ServiceUsage  (FK → Booking)
     *   2. Payments      (FK → Invoice)
     *   3. Invoice       (FK → Booking)
     *   4. Review        (FK → Booking)
     *   5. Booking
     *
     * Chỉ cho phép xóa khi status là checked_out hoặc cancelled.
     */
    @Override
    public void deleteWithHistory(Booking b) {
        Booking.BookingStatus status = b.getStatus();
        if (status != Booking.BookingStatus.checked_out
                && status != Booking.BookingStatus.cancelled) {
            throw new IllegalStateException(
                    "Chỉ có thể xóa lịch sử đặt phòng đã check-out hoặc đã hủy!");
        }

        int bookingId = b.getBookingId();

        // 1. Xóa ServiceUsage
        usageDAO.deleteByBooking(bookingId);

        // 2. Xóa Payments + Invoice (nếu có)
        Invoice invoice = invoiceDAO.findByBookingId(bookingId);
        if (invoice != null) {
            paymentDAO.deleteByInvoice(invoice.getInvoiceId());
            invoiceDAO.delete(invoice);
        }

        // 3. Xóa Review (nếu có)
        Review review = reviewDAO.findByBookingId(bookingId);
        if (review != null) {
            reviewDAO.delete(review);
        }

        // 4. Xóa Booking
        bookingDAO.delete(b);
    }

    @Override
    public BigDecimal calculateRoomCost(Booking b) {
        long nights = Duration.between(b.getCheckIn(), b.getCheckOut()).toDays();
        if (nights < 1) nights = 1;
        return b.getRoom().getRoomType().getPricePerNight().multiply(BigDecimal.valueOf(nights));
    }

    @Override public List<Booking> getActiveBookings() { return bookingDAO.findActiveBookings(); }
    @Override public List<Booking> getAllBookings()     { return bookingDAO.findAll(); }

    @Override public List<Booking> searchByBookingId(int id)         { return bookingDAO.searchByBookingId(id); }
    @Override public List<Booking> searchByCustomerName(String name) { return bookingDAO.searchByCustomerName(name); }
    @Override public List<Booking> searchByCustomerId(int cid)       { return bookingDAO.searchByCustomerId(cid); }
    @Override public List<Booking> searchByRoomNumber(String num)    { return bookingDAO.searchByRoomNumber(num); }
}