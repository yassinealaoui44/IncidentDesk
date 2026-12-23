package ma.itsm.incidentdesk.model;

import java.time.Duration;
public final class ServiceRequest extends TicketKind{
    @Override
    public Priority getPriority() {
        return Priority.NORMALE;
    }

    @Override
    public Duration getSlaDuration() {
        return Duration.ofHours(24);
    }
}
