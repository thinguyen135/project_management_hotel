package org.example.hotel.controller;

import org.example.hotel.model.entity.*;
import org.example.hotel.service.ReviewService;
import org.example.hotel.service.Impl.ReviewServiceImpl;
import java.util.List;

public class ReviewController {
    private final ReviewService service;

    public ReviewController() { this.service = new ReviewServiceImpl(); }
    public ReviewController(ReviewService service) { this.service = service; }

    public Review addReview(Booking b, Customer c, int rating, String comment) { return service.addReview(b, c, rating, comment); }
    public void updateReview(Review r)     { service.updateReview(r); }
    public void toggleVisibility(Review r) { service.toggleVisibility(r); }
    public void deleteReview(Review r)     { service.deleteReview(r); }
    public List<Review> getAll()           { return service.getAll(); }
    public List<Review> getVisible()       { return service.getVisible(); }
    public Review findById(int id)         { return service.findById(id); }
    public Review findByBookingId(int id)  { return service.findByBookingId(id); }
    public Double getAverageRating()       { return service.getAverageRating(); }
    public Long countByRating(int r)       { return service.countByRating(r); }

    public List<Review> searchByCustomerName(String name) { return service.searchByCustomerName(name); }
    public List<Review> searchByCustomerId(int cid)       { return service.searchByCustomerId(cid); }
    public List<Review> searchByRoomNumber(String num)    { return service.searchByRoomNumber(num); }
    public List<Review> searchByComment(String kw)        { return service.searchByComment(kw); }
    public List<Review> searchByBookingId(int bid)        { return service.searchByBookingId(bid); }

    /** Xóa mềm — ẩn đánh giá */
    public void hideReview(Review r) {
        r.setStatus(Review.ReviewStatus.hidden);
        service.updateReview(r);
    }

    /** Hiện lại đánh giá */
    public void showReview(Review r) {
        r.setStatus(Review.ReviewStatus.visible);
        service.updateReview(r);
    }

    /** Xóa hoàn toàn */
    public void hardDeleteReview(Review r)              { service.deleteReview(r); }
}