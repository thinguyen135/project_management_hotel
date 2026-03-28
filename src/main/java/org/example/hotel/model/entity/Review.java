package org.example.hotel.model.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Integer reviewId;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "rating", nullable = false)
    private Integer rating; // 1-5

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "review_date")
    private LocalDateTime reviewDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ReviewStatus status = ReviewStatus.visible;

    public enum ReviewStatus { hidden, visible }

    public Review() {}

    public Review(Booking booking, Customer customer, int rating, String comment) {
        this.booking    = booking;
        this.customer   = customer;
        this.rating     = rating;
        this.comment    = comment;
        this.reviewDate = LocalDateTime.now();
    }

    public Integer getReviewId()          { return reviewId; }
    public void setReviewId(Integer id)   { this.reviewId = id; }
    public Booking getBooking()           { return booking; }
    public void setBooking(Booking b)     { this.booking = b; }
    public Customer getCustomer()         { return customer; }
    public void setCustomer(Customer c)   { this.customer = c; }
    public Integer getRating()            { return rating; }
    public void setRating(Integer r)      { this.rating = r; }
    public String getComment()            { return comment; }
    public void setComment(String c)      { this.comment = c; }
    public LocalDateTime getReviewDate()  { return reviewDate; }
    public void setReviewDate(LocalDateTime d) { this.reviewDate = d; }
    public ReviewStatus getStatus()       { return status; }
    public void setStatus(ReviewStatus s) { this.status = s; }
}