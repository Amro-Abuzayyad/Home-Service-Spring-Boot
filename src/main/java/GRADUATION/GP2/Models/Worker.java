package GRADUATION.GP2.Models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
;import java.util.List;
import java.util.Random;


@Table(name = "worker")
@Entity
public class Worker extends User  {
     private String publicId;
    @NotBlank(message = "nationality number is required")
    @Size(min = 10,max = 10,message = "nationality number should have 10 digits")
    @Column(unique = true)
    private String nationalityNumber;

    private Double wage;
    @Enumerated(EnumType.STRING)
    private WorkerRole workerRole;
    private boolean availability=true;
    private String fcmToken;
    private String profileImage;

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getPublicId() {
        return publicId;
    }

    public void setPublicId(String publicId) {
        this.publicId = publicId;
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    public boolean isAvailability() {
        return availability;
    }

    public void setAvailability(boolean availability) {
        this.availability = availability;
    }



    public Worker() {

    }
    public Double getWage() {
        return wage;
    }

    public void setWage(Double wage) {
        this.wage = wage;
    }

    public WorkerRole getWorkerRole() {
        return workerRole;
    }

    public String getNationalityNumber() {
        return nationalityNumber;
    }

    public void setNationalityNumber(String nationalityNumber) {
       this.nationalityNumber  = nationalityNumber;
    }

    public void setWorkerRole(WorkerRole workerRole) {
        this.workerRole = workerRole;
    }
    @PrePersist
    public void generatePublicId() {
        if (this.publicId == null) {
            String base = (this.getFirstName()+" "+ this.getLastName().toLowerCase()).trim().replaceAll("\\s+", "-");
            String suffix = String.format("%04d", new Random().nextInt(10000));
            this.publicId = base + "-"+suffix;
}
    }

}
