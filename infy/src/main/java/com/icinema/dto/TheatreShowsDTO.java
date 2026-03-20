package com.icinema.dto;

import java.util.List;

public class TheatreShowsDTO {
    private Integer theatreId;
    private String name;
    private String location;
    private String city;
    private List<ShowDTO> shows;

    public TheatreShowsDTO() {}

    public TheatreShowsDTO(Integer theatreId, String name, String location, String city, List<ShowDTO> shows) {
        this.theatreId = theatreId;
        this.name = name;
        this.location = location;
        this.city = city;
        this.shows = shows;
    }

    public Integer getTheatreId() {
        return theatreId;
    }

    public void setTheatreId(Integer theatreId) {
        this.theatreId = theatreId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<ShowDTO> getShows() {
        return shows;
    }

    public void setShows(List<ShowDTO> shows) {
        this.shows = shows;
    }
}
