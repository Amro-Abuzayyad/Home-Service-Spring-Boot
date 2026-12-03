package GRADUATION.GP2.Controllers;

import GRADUATION.GP2.Models.Ticket;
import GRADUATION.GP2.Services.TicketService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ticket")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/create")
    public String createTicket(@RequestBody Ticket ticket){
        return ticketService.createTicket(ticket);
    }

}
