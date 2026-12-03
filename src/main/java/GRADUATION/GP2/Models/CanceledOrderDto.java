package GRADUATION.GP2.Models;

import java.time.LocalDateTime;

public class CanceledOrderDto {
    private Integer id;
    private LocalDateTime orderCreated;

    private OrderStatus orderStatus;
    public CanceledOrderDto(Integer id, LocalDateTime orderCreated, OrderStatus orderStatus) {
        this.id=id;
        this.orderCreated=orderCreated;
        this.orderStatus=orderStatus;
    }

    public Integer getId() {
        return id;
    }

    public LocalDateTime getOrderCreated() {
        return orderCreated;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }
}
