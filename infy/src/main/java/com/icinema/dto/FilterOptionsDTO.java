package com.icinema.dto;

import java.util.List;

public class FilterOptionsDTO {
    private List<String> genres;
    private List<String> languages;
    private List<String> ratings; // Hardcoded static ratings like 4+, 3+

    public FilterOptionsDTO(List<String> genres, List<String> languages, List<String> ratings) {
        this.genres = genres;
        this.languages = languages;
        this.ratings = ratings;
    }

    public List<String> getGenres() { return genres; }
    public void setGenres(List<String> genres) { this.genres = genres; }

    public List<String> getLanguages() { return languages; }
    public void setLanguages(List<String> languages) { this.languages = languages; }

    public List<String> getRatings() { return ratings; }
    public void setRatings(List<String> ratings) { this.ratings = ratings; }
}
