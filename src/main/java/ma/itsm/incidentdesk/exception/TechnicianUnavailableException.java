package ma.itsm.incidentdesk.exception;

public class TechnicianUnavailableException extends RuntimeException {
    public TechnicianUnavailableException(Long technicianId) {
        super("Technician with ID " + technicianId + " is not available" );
    }
}
