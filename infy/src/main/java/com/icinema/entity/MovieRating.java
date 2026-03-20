package com.icinema.entity;

import javax.persistence.*;

@Entity
@Table(name = "movie_ratings")
public class MovieRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rating_id")
    private Integer ratingId;

    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Integer rating;

    @Column(name = "review")
    private String review;

    @Column(name = "rated_at")
    private java.sql.Date ratedAt;

    @Column(name = "review_comments")
    private String reviewComments;

    @Column(name = "rating_date")
    private java.sql.Date ratingDate;

    public MovieRating() {}

    public Integer getRatingId() {
        return ratingId;
    }

    public void setRatingId(Integer ratingId) {
        this.ratingId = ratingId;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public java.sql.Date getRatedAt() {
        return ratedAt;
    }

    public void setRatedAt(java.sql.Date ratedAt) {
        this.ratedAt = ratedAt;
    }

    public String getReviewComments() {
        return reviewComments;
    }

    public void setReviewComments(String reviewComments) {
        this.reviewComments = reviewComments;
    }

    public java.sql.Date getRatingDate() {
        return ratingDate;
    }

    public void setRatingDate(java.sql.Date ratingDate) {
        this.ratingDate = ratingDate;
    }
}
