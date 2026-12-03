package GRADUATION.GP2.Models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class OrderDto {
    private Integer id;

    private LocalDateTime orderCreated;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private OrderStatus orderStatus;

    private Worker worker;
    private LocalDateTime cancelledAt;


    private Double rate;


    public Double getRate() {
        return rate;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public Double totalCost;

    public Double getTotalCost() {
        return totalCost;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public LocalDateTime getOrderCreated() {
        return orderCreated;
    }





    public Worker getWorker() {
        return worker;
    }


    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public Integer getId() {
        return id;
    }

    public OrderDto(Integer id,LocalDateTime orderCreated, LocalDateTime startTime, LocalDateTime endTime, OrderStatus orderStatus, Worker worker,Double rate,LocalDateTime cancelledAt,Double totalCost) {
        this.orderCreated = orderCreated;
        this.id=id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.orderStatus = orderStatus;
        this.worker = worker;
        this.rate=rate;
        this.cancelledAt=cancelledAt;
        this.totalCost=totalCost;

    }
    public OrderDto() {
    }

}
