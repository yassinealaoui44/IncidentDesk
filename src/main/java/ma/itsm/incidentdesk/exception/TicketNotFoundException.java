package ma.itsm.incidentdesk.exception;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(Long TicketId) {
        super("Ticket with ID" + TicketId + "was not found" );
    }
}