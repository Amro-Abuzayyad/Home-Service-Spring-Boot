package GRADUATION.GP2.Services;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;


    public TicketService( TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;

    }
    public String createTicket(Ticket ticket){
       String userName= SecurityContextHolder.getContext().getAuthentication().getName();
       Optional<User> user=userRepository.findByUserName(userName);
       if(user.isPresent()){
           ticket.setUser(user.get());
           ticket.setTicketStatus(TicketStatus.OPEN);
           ticketRepository.save(ticket);
           return ("Ticket Created Successfully");
       }
       return ("no user found");
    }




}
