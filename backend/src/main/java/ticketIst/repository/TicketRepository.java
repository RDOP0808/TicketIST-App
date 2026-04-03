package ticketIst.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ticketIst.model.Ticket;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findById(int ticketId);
    List<Ticket> findByOwnerId(int ownerId);
    List<Ticket> findByOwnerName(String ownerName);
    List<Ticket> findByEventId(int eventId);
    Ticket findTicketById(int id);

}
