package ma.itsm.incidentdesk.model;

import java.time.Duration;

public final class CriticalIncident extends TicketKind {
    @Override
    public Priority getPriority(){
        return Priority.CRITIQUE;
    }
    public Duration getSlaDuration(){
        return Duration.ofHours(2);
    }
}
