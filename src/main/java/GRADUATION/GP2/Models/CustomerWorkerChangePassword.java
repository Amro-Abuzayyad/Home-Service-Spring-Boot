package GRADUATION.GP2.Models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class CustomerWorkerChangePassword {
    @NotBlank(message = "new password is required")
    @Size(min = 6,max = 10,message = "new password should at least 6 character and at most 10 character")

    private String newPassword;
    @NotBlank(message = "confirm new password is required")
    @Size(min = 6,max = 10,message = "confirm new password should at least 6 character and at most 10 character")

    private String confirmNewPassword;

    public String getNewPassword() {
        return newPassword;
    }

    public String getConfirmNewPassword() {
        return confirmNewPassword;
    }
}
