package GRADUATION.GP2.Models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class WorkerDashBoard {
    private String fullName;
    private List<Order> listOfOrders;
    @JsonProperty("averageRating")
    private Double rate;
    private long completed;
    private long pending;
    private long canceled;
    private Integer id;
    private String phoneNumber;
    private Double wage;

    public String getPhoneNumber() {
        return phoneNumber;
    }

    private List<Review> reviews;

    public WorkerDashBoard(String fullName,List<Review> reviews, Double rate,
                           long completed, long pending, long canceled,String phoneNumber,Double wage) {
        this.fullName = fullName;
        this.reviews=reviews;
        this.rate = rate;

        this.completed = completed;
        this.pending = pending;
        this.canceled = canceled;
        this.phoneNumber=phoneNumber;
        this.wage=wage;
    }

    public Double getWage() {
        return wage;
    }

    public String getFullName() {
        return fullName;
    }

    public List<Order> getListOfOrders() {
        return listOfOrders;
    }

    public Double getRate() {
        return rate;
    }



    public long getCompleted() {
        return completed;
    }

    public long getPending() {
        return pending;
    }

    public long getCanceled() {
        return canceled;
    }

    public Integer getId() {
        return id;
    }

    public List<Review> getReviews() {
        return reviews;
    }
}
