package com.icinema.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name = "movies")
public class Movie {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "movie_id")
    private Integer movieId;
    
    @Column(nullable = false, length = 150)
    private String title;
    
    @Column(name = "image_url", length = 255)
    private String imageUrl;
    
    @Column(length = 500)
    private String description;
    
    @Column(nullable = false, length = 50)
    private String genre;
    
    @Column(length = 50)
    private String language;
    
    @Column(name = "censor_rating", length = 10)
    private String censorRating;
    
    @Column(name = "release_date")
    private LocalDate releaseDate;
    
    @Column(name = "avg_rating", precision = 2, scale = 1)
    private BigDecimal avgRating;
    
    @Column(name = "rating_count")
    private Integer ratingCount;
    
    @Column(name = "is_active")
    private Boolean isActive;

    public Movie() {
    }

    public Integer getMovieId() { return movieId; }
    public void setMovieId(Integer movieId) { this.movieId = movieId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getCensorRating() { return censorRating; }
    public void setCensorRating(String censorRating) { this.censorRating = censorRating; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public BigDecimal getAvgRating() { return avgRating; }
    public void setAvgRating(BigDecimal avgRating) { this.avgRating = avgRating; }

    public Integer getRatingCount() { return ratingCount; }
    public void setRatingCount(Integer ratingCount) { this.ratingCount = ratingCount; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
