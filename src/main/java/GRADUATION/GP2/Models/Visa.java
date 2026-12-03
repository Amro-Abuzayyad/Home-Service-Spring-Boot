package GRADUATION.GP2.Models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Date;

@Entity
@Table(name = "Visa")
public class Visa {
    @Id
    @GeneratedValue
    private Integer id;
    @Pattern(regexp = "^\\d{4}\\s\\d{4}\\s\\d{4}\\s\\d{4}$",message = "cardHolderNumber should with this represent :XXXX XXXX XXXX XXXX ")
    private String cardHolderName;
    @DateTimeFormat(pattern = "MM/yy")
    @Column(nullable = false)
    private YearMonth cardExpiredDate;
    @Column(nullable = false,length = 3)
    @Size(min = 3,max = 3,message = "securityNumber should contain 3 digits")
    private String securityNumber;
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public YearMonth getCardExpiredDate() {
        return cardExpiredDate;
    }

    public void setCardExpiredDate(YearMonth cardExpiredDate) {
        this.cardExpiredDate = cardExpiredDate;
    }

    public String getSecurityNumber() {
        return securityNumber;
    }

    public void setSecurityNumber(String securityNumber) {
        this.securityNumber = securityNumber;
    }

    public Visa(String cardHolderName, YearMonth cardExpiredDate, String securityNumber) {

        this.cardHolderName = cardHolderName;
        this.cardExpiredDate = cardExpiredDate;
        this.securityNumber = securityNumber;
    }
        public static String maskCardNumber(String cardNumber) {
            String clean = cardNumber.replaceAll("\\s+", "");
            if (clean.length() < 4) {
                throw new IllegalArgumentException("Invalid card number.");
            }
            String last4 = clean.substring(clean.length() - 4);
            return "XXXX XXXX XXXX " + last4;
        }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
// getters/setters...
    }


