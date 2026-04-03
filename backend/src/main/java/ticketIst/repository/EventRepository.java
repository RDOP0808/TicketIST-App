package ticketIst.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ticketIst.model.Event;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    Event findById(long id);
}
