package ma.itsm.incidentdesk.model.dto;
import java.time.Instant;

public record SlaAlert(Long alertId, Long ticketId, AlertType type,Instant createdAt,String message) {
    public enum AlertType {
        SLA_AT_RISK,
        SLA_EXCEEDED
    }
}
