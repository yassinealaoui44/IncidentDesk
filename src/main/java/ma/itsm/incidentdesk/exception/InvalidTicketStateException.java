package ma.itsm.incidentdesk.exception;
import ma.itsm.incidentdesk.model.TicketStatus;
public class InvalidTicketStateException extends RuntimeException {
    public InvalidTicketStateException(TicketStatus currentStatus,TicketStatus requestedStatus) {
        super("Invalid status transition from " + currentStatus + " to " + requestedStatus);
    }
}
