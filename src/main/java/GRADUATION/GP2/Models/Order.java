    package GRADUATION.GP2.Models;

    import com.fasterxml.jackson.annotation.JsonFormat;
    import jakarta.persistence.*;
    import jakarta.validation.constraints.NotNull;
    import jakarta.validation.constraints.PastOrPresent;

    import java.time.Duration;
    import java.time.LocalDate;
    import java.time.LocalDateTime;
    import java.time.LocalTime;

    @Table(name = "orde_r")
    @Entity
    public class Order {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        @NotNull(message = "Order date is required")
        @PastOrPresent(message = "Order date cannot be in the future")
        private LocalDateTime orderCreated;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime startTime;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime endTime;
        @Enumerated(EnumType.ORDINAL)
        private OrderStatus orderStatus;
        private OrderType orderType;
        @ManyToOne
        @JoinColumn(name = "customer_id")
        private Customer customer;
        @ManyToOne
        @JoinColumn(name = "worker_id")
        private Worker worker;

        private Double rate;
        private String comment;
        private String description;
        private LocalDateTime cancelledAt;



        public Order() {
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
        public LocalDateTime getCancelledAt() {
            return cancelledAt;
        }

        public void setCancelledAt(LocalDateTime cancelledAt) {
            this.cancelledAt = cancelledAt;
        }
        private Double workerLat;
        private Double workerLng;
        private String estimatedArrivalTime;
        private Double cost;
        private Double tax=0.15;
        private Double totalCost;

        public void setOrderType(OrderType orderType) {
            this.orderType = orderType;
        }

        public Double getCost() {
            return cost;
        }

        public void setCost(Double cost) {
            this.cost = cost;
        }

        public Double getTax() {
            return tax;
        }

        public void setTax(Double tax) {
            this.tax = tax;
        }

        public Double getTotalCost() {
            return totalCost;
        }

        public void setTotalCost(Double totalCost) {
            this.totalCost = totalCost;
        }

        public Double getRate() {
            return rate;
        }

        public void setRate(Double rate) {
            this.rate = rate;
        }

        public String getComment() {
            return comment;
        }

        public void setComment(String comment) {
            this.comment = comment;
        }
        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }


        public void setCustomer(Customer customer) {
            this.customer = customer;
        }

        public void setWorker(Worker worker) {
            this.worker = worker;
        }


        public LocalDateTime getOrderCreated() {
            return orderCreated;
        }

        public void setOrderCreated(LocalDateTime orderCreated) {
            this.orderCreated = orderCreated;
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public Customer getCustomer() {
            return customer;
        }

        public Worker getWorker() {
            return worker;
        }


        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }

        public LocalDateTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalDateTime endTime) {
            this.endTime = endTime;
        }

        public OrderStatus getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatus(OrderStatus orderStatus) {
            this.orderStatus = orderStatus;
        }

        public OrderType getOrderType() {
            return orderType;
        }

        public Double getWorkerLat() {
            return workerLat;
        }

        public Double getWorkerLng() {
            return workerLng;
        }


        public String getEstimatedArrivalTime() {
            return estimatedArrivalTime;
        }

        public void setEstimatedArrivalTime(String estimatedArrivalTime) {
            this.estimatedArrivalTime = estimatedArrivalTime;
        }

        public void setWorkerLat(Double workerLat) {
            this.workerLat = workerLat;
        }

        public void setWorkerLng(Double workerLng) {
            this.workerLng = workerLng;
        }
    }
