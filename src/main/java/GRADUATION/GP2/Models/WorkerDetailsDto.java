package GRADUATION.GP2.Models;

import java.util.List;

public class WorkerDetailsDto {
    private String name;
    private String role;
    private boolean available;
    private double rating;
    private double hourlyRate;
    private List<Review> reviews;
    private String publicId;

    public WorkerDetailsDto(String name, String role, boolean available, double rating, double hourlyRate, List<Review> reviews, String publicId) {
        this.name = name;
        this.role = role;
        this.available = available;
        this.rating = rating;
        this.hourlyRate = hourlyRate;
        this.reviews = reviews;
        this.publicId=publicId;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public boolean isAvailable() {
        return available;
    }

    public double getRating() {
        return rating;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public String getPublicId() {
        return publicId;
    }

    public List<Review> getReviews() {
        return reviews;
    }
}
