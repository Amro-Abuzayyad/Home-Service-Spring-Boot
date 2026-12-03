package GRADUATION.GP2.Models;

public class WorkerWithRating {
    private Worker worker;
    private double averageRating;
    long orderCount;

    public WorkerWithRating(Worker worker, double averageRating,long orderCount) {
        this.worker = worker;
        this.averageRating = averageRating;
        this.orderCount=orderCount;
    }

    public long getOrderCount() {
        return orderCount;
    }

    public Worker getWorker() {
        return worker;
    }

    public double getAverageRating() {
        return averageRating;
    }
}

