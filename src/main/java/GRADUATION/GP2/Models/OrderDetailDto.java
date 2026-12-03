package GRADUATION.GP2.Models;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderDetailDto {
    private Integer id;

    private String orderCreated;
    private String startTime;
    private String endTime;

    private Double cost;
    private Double tax=0.15;
    private Double totalCost;
    private String totalTime;

    public Double getTax() {
        return tax;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public String getOrderCreated() {
        return orderCreated;
    }


    public String getTotalTime() {
        return totalTime;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public Integer getId() {
        return id;
    }

    public Double getCost() {
        return cost;
    }

    public OrderDetailDto(Integer id, LocalDateTime orderCreated, LocalDateTime startTime, LocalDateTime endTime, Double cost, Double tax, Double totalCost) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
        this.orderCreated = orderCreated.format(dateFormatter);
        this.id=id;
        this.startTime = startTime.toLocalTime().format(timeFormatter);
        this.endTime = endTime.toLocalTime().format(timeFormatter);
        Duration duration = Duration.between(startTime, endTime);
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        long seconds = duration.getSeconds() % 60;
        this.totalTime = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        this.cost = cost;
        this.tax=tax;
        this.totalCost=totalCost;

    }
}
