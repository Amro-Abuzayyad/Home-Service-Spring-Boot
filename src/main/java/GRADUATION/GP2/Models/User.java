package GRADUATION.GP2.Models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;


@Entity
@Table(name = "user")
@Inheritance(strategy = InheritanceType.JOINED)
public class   User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Enumerated(EnumType.STRING)
    private UserRole userRole;
    @NotBlank(message = "username is required")
    @Size(min = 5,max = 10,message = "username should at least 3 character and most 15 character")
    @Column(unique = true)
    private String userName;
    @Column(unique = true)
    private String password;
    @Size(min = 3,max = 15,message = "firstname should at least 3 character and most 15 character")
    private String firstName;
    @Size(min = 3,max = 15,message = "lastname should at least 3 character and most 15 character")
    private String lastName;
    @Pattern(regexp = "^((\\+962|00962|0)7[789]\\d{7})$",message = "please enter a valid phone number")
    private String phoneNumber;
    @OneToMany(mappedBy = "user")
    private List<Ticket> tickets;

    public User(Integer id,UserRole userRole,String userName,String password,String firstName,String lastName) {
        this.id = id;
        this.userRole=userRole;
        this.userName=userName;
        this.password=password;
        this.firstName=firstName;
        this.lastName=lastName;
    }

    public User(){

    }
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    public UserRole getUserRole(UserRole userRole) {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }
}
