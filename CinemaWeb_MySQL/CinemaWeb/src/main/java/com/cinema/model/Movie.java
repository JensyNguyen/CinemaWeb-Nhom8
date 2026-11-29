package com.cinema.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Phim. */
@Entity
@Table(name = "movies")
public class Movie {
    @Id
    private String id;
    private String title;
    private String genre;
    @Column(name = "duration_minutes")
    private int duration;
    @Column(name = "age_limit")
    private int ageLimit;
    @Enumerated(EnumType.STRING)
    private MovieStatus status;

    protected Movie() {
    }

    public Movie(String id, String title, String genre, int duration, int ageLimit, MovieStatus status) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.ageLimit = ageLimit;
        this.status = status;
    }

    public boolean isShowing() { return status == MovieStatus.SHOWING; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
    public int getAgeLimit() { return ageLimit; }
    public void setAgeLimit(int ageLimit) { this.ageLimit = ageLimit; }
    public MovieStatus getStatus() { return status; }
    public void setStatus(MovieStatus status) { this.status = status; }
}
