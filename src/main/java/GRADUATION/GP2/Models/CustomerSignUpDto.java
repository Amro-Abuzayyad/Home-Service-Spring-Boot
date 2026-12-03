package GRADUATION.GP2.Models;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public class CustomerSignUpDto{
    @Size(min = 6,max = 30,message = " full name should at least 6 character and most 30 character")
    @Pattern(regexp = "^[A-Z][a-z]+ [A-Z][a-z]+$",message ="Full name must contain first and last name, each starting with an uppercase letter and only letters")
    private String fullName;

    @Size(min = 5,max = 10,message = "the username should at least 5 character and most 10 character")
    @Column(unique = true,nullable = false)
    @NotBlank(message = "user name is required")
    private String userName;
    @NotBlank(message = "Password is required")
    @Pattern(
            regexp = "^[A-Z](?=.*[!@#$%^&*()_+\\-={}\\[\\]:\";'<>?,./]).{7,15}$",
            message = "Password must start with a capital letter, include at least one special character, and be 8–16 characters long."
    )
    private String password;

    @Pattern(regexp = "^((\\+962|00962|0)7[789]\\d{7})$",message = "please enter a valid phone number")
    @Column(unique = true, nullable = false)
    private String phoneNumber;

    public String getFullName(){
        return fullName;
    }

    public String getUserName() {
        return userName;
    }

    public String getPassword() {
        return password;
    }
    public String getPhoneNumber() {
        return phoneNumber;
    }





}
