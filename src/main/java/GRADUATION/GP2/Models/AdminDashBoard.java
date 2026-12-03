package GRADUATION.GP2.Models;

import java.util.List;

public class AdminDashBoard {
    private long ticketNumber;
    private long workerNumber;
    private long customerNumber;
    private String workerName;
    private String customerName;
    private List<ReviewDetailDto> reviews;

    public AdminDashBoard(String customerName, String workerName, List<ReviewDetailDto> reviews, long ticket, long worker, long customer) {
        this.ticketNumber = ticket;
        this.workerNumber = worker;
        this.customerName = customerName;
        this.customerNumber=customer;
        this.workerName=workerName;
        this.reviews=reviews;
    }


    public String getWorkerName() {
        return workerName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<ReviewDetailDto> getReviews() {
        return reviews;
    }

    public long getTicketNumber() {
        return ticketNumber;
    }

    public long getWorkerNumber() {
        return workerNumber;
    }

    public long getCustomerNumber() {
        return customerNumber;
    }
}
