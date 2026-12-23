package ma.itsm.incidentdesk.model.dto;

public record SlaMetrics(long totalTickets,long openTickets,long inProgressTickets,long resolvedTickets, long overdueTickets, long atRiskTickets, double slaComplianceRate) {
}
