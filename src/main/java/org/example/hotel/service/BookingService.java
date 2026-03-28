package org.example.hotel.service;

import org.example.hotel.model.entity.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingService {
    Booking createBooking(Customer customer, Room room,
                          LocalDateTime checkIn, LocalDateTime checkOut, Employee employee);
    void checkIn(Booking booking);
    void checkOut(Booking booking);
    void cancelBooking(Booking booking);
    BigDecimal calculateRoomCost(Booking booking);
    List<Booking> getActiveBookings();
    List<Booking> getAllBookings();

    Booking findById(int id);
    void updateBooking(Booking b);
    void deleteBooking(Booking b);

    /**
     * Xóa booking kèm toàn bộ dữ liệu liên quan:
     * ServiceUsage → Payments → Invoice → Review → Booking
     * Chỉ áp dụng cho booking có trạng thái checked_out hoặc cancelled.
     */
    void deleteWithHistory(Booking b);

    List<Booking> searchByBookingId(int bookingId);
    List<Booking> searchByCustomerName(String name);
    List<Booking> searchByCustomerId(int customerId);
    List<Booking> searchByRoomNumber(String roomNumber);
}