package GRADUATION.GP2.Models;

import jakarta.persistence.*;

@Table(name = "ticket")
@Entity

public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String ticketDescription;
    private String ticketTitle;
    @Enumerated(EnumType.STRING)
    private TicketStatus ticketStatus;

    public TicketStatus getTicketStatus() {
        return ticketStatus;
    }

    public void setTicketStatus(TicketStatus ticketStatus) {
        this.ticketStatus = ticketStatus;
    }

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Ticket() {}
    public Ticket(String ticketTitle,String ticketDescription){
        this.ticketTitle=ticketTitle;
        this.ticketDescription=ticketDescription;
    }

    public String getTicketDescription() {
        return ticketDescription;
    }

    public void setTicketDescription(String ticketDescription) {
        this.ticketDescription = ticketDescription;
    }

    public String getTicketTitle() {
        return ticketTitle;
    }

    public void setTicketTitle(String ticketTitle) {
        this.ticketTitle = ticketTitle;
    }

    public Integer getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
