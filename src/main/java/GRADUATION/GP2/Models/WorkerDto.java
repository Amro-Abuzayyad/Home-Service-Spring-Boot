package GRADUATION.GP2.Models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WorkerDto {
    private String firstName;
    private String lastName;

    private Double wage;
    private WorkerRole workerRole;
    private Double rate;
    private boolean availability;
    private String publicId;
    private long orderCount;



    public boolean isAvailability() {
        return availability;
    }


    public WorkerDto(String fullName, Double wage, WorkerRole workerRole, Double rate,boolean availability,String publicId,long orderCount){
        String[] parts = fullName.trim().split("\\s+", 2);
        this.firstName = parts[0];
        this.lastName = parts.length > 1 ? parts[1] : "";
        this.wage=wage;
        this.workerRole=workerRole;
        this.rate=rate;
        this.availability=availability;
        this.publicId=publicId;
        this.orderCount=orderCount;

    }
    public String getFirstName() {

        return firstName;
    }
    @JsonProperty("fullName")

    public String getFullName(){
        return (firstName + " " + lastName).trim();
    }
    public Double getWage() {
        return wage;
    }

    public WorkerRole getWorkerRole() {
        return workerRole;
    }




}
