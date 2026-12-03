package GRADUATION.GP2.Models;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

public class AdminDto implements UserDetails {
    @Column(unique = true,nullable = false)
    @NotEmpty
    @Size(min = 6,message = "please the password should at least 6 and at most 12")
    private String password;
    @Size(min = 4,max = 10,message = "please User name should at least 4 and at most 10 ")
    @Column(unique = true,nullable = false)
    private String userName;
 public AdminDto(String userName,String password){
     this.userName=userName;
     this.password=password;
 }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority("ROLE_ADMIN"));

    }

    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return userName;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }


}
