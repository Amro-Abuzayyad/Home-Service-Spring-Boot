package GRADUATION.GP2.Models;

public class Review {
    private String fullName;
    private double rating;
    private String comment;
    private String workerName;


    public Review(String fullName, double rating, String comment) {
        this.fullName = fullName;
        this.rating = rating;
        this.comment = comment;

    }

    public String getName() { return fullName; }
    public double getRating() { return rating; }
    public String getComment() { return comment; }

}
