package org.example.hotel.service;

import org.example.hotel.model.entity.*;
import java.util.List;

public interface ReviewService {
    Review addReview(Booking booking, Customer customer, int rating, String comment);
    void updateReview(Review review);
    void toggleVisibility(Review review);
    void deleteReview(Review review);
    List<Review> getAll();
    List<Review> getVisible();
    List<Review> getByCustomer(int cid);
    Review findById(int id);
    Review findByBookingId(int bookingId);
    Double getAverageRating();
    Long countByRating(int rating);

    List<Review> searchByCustomerName(String name);
    List<Review> searchByCustomerId(int customerId);
    List<Review> searchByRoomNumber(String roomNumber);
    List<Review> searchByComment(String keyword);
    List<Review> searchByBookingId(int bookingId);
}