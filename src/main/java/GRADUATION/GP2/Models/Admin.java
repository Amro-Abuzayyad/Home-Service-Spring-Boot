package GRADUATION.GP2.Models;

import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;


import java.util.Collection;
import java.util.Collections;

@Table(name = "admin")
@Entity
public class Admin extends User  {

    @Email
    @NotEmpty
    private String email;
    public Admin() {}

    public Admin(UserRole role, String userName, String password, String firstName, String lastName, String email) {
        super(null, role, userName, password, firstName, lastName);
        this.email = email;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


}
