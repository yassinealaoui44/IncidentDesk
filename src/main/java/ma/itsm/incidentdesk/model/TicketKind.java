package ma.itsm.incidentdesk.model;

import java.time.Duration;

public abstract sealed class TicketKind
        permits CriticalIncident,
        ServiceRequest,
        ScheduledMaintenance {

    public enum Priority {
        CRITIQUE,
        NORMALE,
        BASSE
    }

    public abstract Priority getPriority();

    public abstract Duration getSlaDuration();
}