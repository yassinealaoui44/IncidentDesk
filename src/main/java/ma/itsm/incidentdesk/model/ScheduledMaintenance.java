package ma.itsm.incidentdesk.model;

import java.time.Duration;

public final class ScheduledMaintenance extends TicketKind {
    @Override
    public Priority getPriority(){
        return Priority.BASSE;
    }
    public Duration getSlaDuration(){
        return Duration.ofHours(72);
    }
}

