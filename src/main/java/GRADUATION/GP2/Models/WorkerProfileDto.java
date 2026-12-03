package GRADUATION.GP2.Models;

public class WorkerProfileDto {
    private Integer id;
    private String name;
    private WorkerRole workerRole;
    private Double averageRating;
    private String phoneNumber;

    public String getName() {
        return name;
    }

    public WorkerRole getWorkerRole() {
        return workerRole;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Integer getId() {
        return id;
    }

    public WorkerProfileDto(Integer id, String name, WorkerRole workerRole, Double averageRating, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.workerRole = workerRole;
        this.averageRating = averageRating;
        this.phoneNumber = phoneNumber;
    }
}
