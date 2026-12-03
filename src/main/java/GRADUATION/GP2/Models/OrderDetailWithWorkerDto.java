package GRADUATION.GP2.Models;

import java.time.LocalDateTime;

public class OrderDetailWithWorkerDto {
    private Integer orderId;
    private Integer customerId;
    private Integer workerId;
    private String customerName;
    private String workerName;
    private String orderCreated; // converted from LocalDateTime to String
    private String startTime;
    private String endTime;
    private String orderStatus;
    private Double rate;
    private String cancelledAt;
    private Double totalCost;




        public Double getRate() {
            return rate;
        }

    public String getWorkerName() {
        return workerName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public Integer getWorkerId() {
        return workerId;
    }

    public String getCancelledAt() {
            return cancelledAt;
        }


        public Double getTotalCost() {
            return totalCost;
        }

        public String getOrderStatus() {
            return orderStatus;
        }

        public String getOrderCreated() {
            return orderCreated;
        }







        public String getStartTime() {
            return startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public Integer getOrderId() {
            return orderId;
        }

    public OrderDetailWithWorkerDto(Integer orderId, Integer customerId, Integer workerId,
                                    String customerName, String workerName,
                                    LocalDateTime orderCreated, LocalDateTime startTime,
                                    LocalDateTime endTime, OrderStatus orderStatus,
                                    Double rate, LocalDateTime cancelledAt, Double totalCost) {

        this.orderId = orderId;
        this.customerId = customerId;
        this.workerId = workerId;
        this.customerName = customerName;
        this.workerName = workerName;
        this.orderCreated = orderCreated != null ? orderCreated.toString() : null;
        this.startTime = startTime != null ? startTime.toString() : null;
        this.endTime = endTime != null ? endTime.toString() : null;
        this.orderStatus = orderStatus != null ? orderStatus.name() : null;
        this.rate = rate;
        this.cancelledAt = cancelledAt != null ? cancelledAt.toString() : null;
        this.totalCost = totalCost;
    }
        public  OrderDetailWithWorkerDto(){

        }


    }


