package ma.itsm.incidentdesk.model.dto;
import java.time.Instant;
import java.time.Duration;

public record SlaSnapshot(Long ticketId, Duration slaDuration, Duration remainingTime, Instant deadline, SlaState state) {
    public enum SlaState{
        NORMAL,
        A_RISQUE,
        DEPASSE,
        RESPECTE
    }
}
