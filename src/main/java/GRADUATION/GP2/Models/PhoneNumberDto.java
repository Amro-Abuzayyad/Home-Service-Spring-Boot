package GRADUATION.GP2.Models;

import jakarta.validation.constraints.Pattern;

public class PhoneNumberDto {
    @Pattern(regexp = "^((\\+962|00962|0)7[789]\\d{7})$",message = "please enter a valid phone number")

    private String phoneNumber;

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
