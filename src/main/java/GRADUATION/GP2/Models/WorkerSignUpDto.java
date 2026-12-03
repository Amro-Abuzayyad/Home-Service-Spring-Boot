package GRADUATION.GP2.Models;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.*;

public class WorkerSignUpDto {
    @NotBlank(message = "full name is required")
    @Size(min = 6, max = 30, message = "Full name must be between 3 and 30 characters")
    @Column(nullable = false)
    @Pattern(
            regexp = "^[A-Z][a-z]+ [A-Z][a-z]+$",
            message = "Full name must contain first and last name, each starting with an uppercase letter and only letters"
    )    private String fullName;
    @NotBlank(message = "username is required")
    @Size(min = 5,max = 10,message = "username should at least 3 character and most 15 character")
    String userName;
    @NotBlank(message = "password is required")
    @Pattern(
            regexp = "^[A-Z](?=.*[!@#$%^&*()_+\\-={}\\[\\]:\";'<>?,./]).{7,15}$",
            message = "Password must start with a capital letter, include at least one special character, and be 8–16 characters long."
    )
   private String password;
    @NotBlank(message = "nationality number is required")
    @Size(min = 10,max = 10,message = "nationality number should have 10 digits")
    @Column(unique = true)
    private String nationalityNumber;
    @Enumerated(EnumType.STRING)
    @NotNull(message = "workerRole is required")
    private WorkerRole workerRole;
    @Pattern(regexp = "^((\\+962|00962|0)7[789]\\d{7})$",message = "please enter a valid phone number")
    @Column(unique = true, nullable = false)
    private String phoneNumber;
    @NotNull(message = "wage is required")
    @Positive(message = "wage must be a positive value")
    private Double wage;
    private String profileImage;

    public String getProfileImage() {
        return profileImage;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUserName() {
        return userName;
    }


    public String getPassword() {
        return password;
    }


    public String  getNationalityNumber() {
        return nationalityNumber;
    }


    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Double getWage() {
        return wage;
    }


    public WorkerRole getWorkerRole() {
        return workerRole;
    }


}
