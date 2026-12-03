package GRADUATION.GP2.Repositories;

import GRADUATION.GP2.Models.Ticket;
import GRADUATION.GP2.Models.TicketStatus;
import GRADUATION.GP2.Models.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface TicketRepository extends JpaRepository<Ticket,Integer> {
    List<Ticket> findByUser_UserRole(UserRole userRole);

    int countByTicketStatus(TicketStatus ticketStatus);

    Integer countByUser_UserRole(UserRole userRole);
}
