package dto;
import java.time.Duration;
import java.time.Instant;
import ma.itsm.incidentdesk.model.*;
public record SlaSnapshot(Long ticketId,Duration slaDuration,Duration remaininTime,Instant deadline, TicketStatus state) {
}
