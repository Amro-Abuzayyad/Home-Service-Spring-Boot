package GRADUATION.GP2.Models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

@Table(name = "customer")
@Entity

public class Customer extends User{




    @Embedded
    private CustomerAddress customerAddress;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "customer")
    private List<Visa> visas;
    private int point;
    private String fcmToken;

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    public Customer() {

    }




    public int getPoint() {

        return point;
    }

    public void setPoint(int point) {
        this.point = point;
    }

    public CustomerAddress getCustomerAddress() {
        return customerAddress;
    }

    public  List<Visa> getVisa() {
        return visas;
    }

    public void setVisa(List<Visa> visa) {
        this.visas = visa;
    }

    public void setCustomerAddress(CustomerAddress customerAddress) {
        this.customerAddress = customerAddress;
    }
}
