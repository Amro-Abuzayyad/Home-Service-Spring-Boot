package GRADUATION.GP2.Models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class CustomerWorkerForgetPassword {
    private String userName;
    private String phoneNumber;
    @NotBlank(message = "new password is required")
    @Size(min = 6,max = 10,message = "new password should at least 6 character and at most 10 character")
    private String newPassword;
    @NotBlank(message = "confirm new password is required")
    @Size(min = 6,max = 10,message = "confirm new password should at least 6 character and at most 10 character")
    private String confirmPassword;
    private String nationalityNumber;

    public String getNationalityNumber() {
        return nationalityNumber;
    }
    public CustomerWorkerForgetPassword(String userName,String newPassword,String confirmPassword,String phoneNumber,String nationalityNumber){
        this.userName=userName;
        this.newPassword=newPassword;
        this.confirmPassword=confirmPassword;
        this.phoneNumber=phoneNumber;
        this.nationalityNumber=nationalityNumber;
    }



    public String getPhoneNumber() {
        return phoneNumber;
    }


    public String getUserName() {
        return userName;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }
}
