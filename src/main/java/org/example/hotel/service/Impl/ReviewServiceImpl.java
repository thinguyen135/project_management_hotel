package org.example.hotel.service.Impl;

import org.example.hotel.model.dao.ReviewDAO;
import org.example.hotel.model.entity.*;
import org.example.hotel.service.ReviewService;
import java.util.List;

public class ReviewServiceImpl implements ReviewService {
    private final ReviewDAO dao = new ReviewDAO();

    @Override public Review addReview(Booking booking, Customer customer, int rating, String comment) {
        if (rating < 1 || rating > 5)
            throw new IllegalArgumentException("Điểm đánh giá phải từ 1 đến 5!");
        if (booking.getStatus() != Booking.BookingStatus.checked_out)
            throw new IllegalArgumentException("Chỉ có thể đánh giá sau khi đã check-out!");
        if (dao.findByBookingId(booking.getBookingId()) != null)
            throw new IllegalArgumentException("Đặt phòng này đã được đánh giá rồi!");
        Review review = new Review(booking, customer, rating, comment);
        dao.save(review);
        return review;
    }
    @Override public void updateReview(Review r) {
        if (r.getRating() < 1 || r.getRating() > 5)
            throw new IllegalArgumentException("Điểm đánh giá phải từ 1 đến 5!");
        dao.update(r);
    }
    @Override public void toggleVisibility(Review r) {
        r.setStatus(r.getStatus() == Review.ReviewStatus.visible
                ? Review.ReviewStatus.hidden : Review.ReviewStatus.visible);
        dao.update(r);
    }
    @Override public void deleteReview(Review r)        { dao.delete(r); }
    @Override public List<Review> getAll()               { return dao.findAll(); }
    @Override public List<Review> getVisible()           { return dao.findVisible(); }
    @Override public List<Review> getByCustomer(int cid){ return dao.findByCustomer(cid); }
    @Override public Review findById(int id)             { return dao.findById(id); }
    @Override public Review findByBookingId(int bid)     { return dao.findByBookingId(bid); }
    @Override public Double getAverageRating()           { return dao.getAverageRating(); }
    @Override public Long countByRating(int r)           { return dao.countByRating(r); }

    @Override public List<Review> searchByCustomerName(String name) { return dao.searchByCustomerName(name); }
    @Override public List<Review> searchByCustomerId(int cid)       { return dao.searchByCustomerId(cid); }
    @Override public List<Review> searchByRoomNumber(String num)    { return dao.searchByRoomNumber(num); }
    @Override public List<Review> searchByComment(String kw)        { return dao.searchByComment(kw); }
    @Override public List<Review> searchByBookingId(int bid)        { return dao.searchByBookingId(bid); }
}