package GRADUATION.GP2.Models;

public class ReviewDetailDto {
    private String workerName;
    private String customerName;
    private Double rate;
    private String comment;

    public String getWorkerName() {
        return workerName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Double getRate() {
        return rate;
    }

    public String getComment() {
        return comment;
    }

    public ReviewDetailDto(String customerName, String workerName, Double rate, String comment) {
        this.customerName=customerName;
        this.workerName=workerName;
        this.rate=rate;
        this.comment=comment;
    }
}
