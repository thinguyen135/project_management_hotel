package org.example.hotel.controller;

import org.example.hotel.model.entity.*;
import org.example.hotel.service.BookingService;
import org.example.hotel.service.Impl.BookingServiceImpl;

import java.time.LocalDateTime;
import java.util.List;

public class BookingController {
    private final BookingService service;

    public BookingController(BookingService service) { this.service = service; }
    public BookingController()                       { this.service = new BookingServiceImpl(); }

    public Booking createBooking(Customer customer, Room room,
                                 LocalDateTime checkIn, LocalDateTime checkOut, Employee employee) {
        return service.createBooking(customer, room, checkIn, checkOut, employee);
    }
    public void checkIn(Booking b)           { service.checkIn(b); }
    public void checkOut(Booking b)          { service.checkOut(b); }
    public void cancelBooking(Booking b)     { service.cancelBooking(b); }
    public List<Booking> getActiveBookings() { return service.getActiveBookings(); }
    public List<Booking> getAllBookings()     { return service.getAllBookings(); }

    public Booking findById(int id)          { return service.findById(id); }
    public void updateBooking(Booking b)     { service.updateBooking(b); }
    public void deleteBooking(Booking b)     { service.deleteBooking(b); }

    /**
     * Xóa booking lịch sử kèm toàn bộ dữ liệu liên quan.
     * Chỉ áp dụng cho booking checked_out hoặc cancelled.
     */
    public void deleteWithHistory(Booking b) { service.deleteWithHistory(b); }

    public List<Booking> searchByBookingId(int id)         { return service.searchByBookingId(id); }
    public List<Booking> searchByCustomerName(String name) { return service.searchByCustomerName(name); }
    public List<Booking> searchByCustomerId(int cid)       { return service.searchByCustomerId(cid); }
    public List<Booking> searchByRoomNumber(String num)    { return service.searchByRoomNumber(num); }
}