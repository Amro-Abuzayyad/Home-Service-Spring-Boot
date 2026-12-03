package GRADUATION.GP2.Models;

public class TicketDto {
    private String title;
    private String Description;
    private Integer id;
    private String phoneNumber;

    private String fullName;
    private TicketStatus ticketStatus;

    public TicketDto(Integer id,String fullName,TicketStatus ticketStatus,String title, String description ,String phoneNumber) {
        this.id=id;
        this.fullName=fullName;
        this.ticketStatus=ticketStatus;
        this.ticketStatus=ticketStatus;
        this.title = title;
        Description = description;

        this.phoneNumber=phoneNumber;

    }

    public Integer getId() {
        return id;
    }

    public TicketStatus getTicketStatus() {
        return ticketStatus;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return Description;
    }
}
