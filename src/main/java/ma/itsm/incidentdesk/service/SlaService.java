package ma.itsm.incidentdesk.service;

import ma.itsm.incidentdesk.model.TicketKind;
import java.time.Instant;
import java.time.Duration;
import java.util.List;

import ma.itsm.incidentdesk.model.Ticket;
import ma.itsm.incidentdesk.model.TicketStatus;
import ma.itsm.incidentdesk.model.dto.SlaMetrics;
import ma.itsm.incidentdesk.model.dto.SlaSnapshot;
public class SlaService {
    public Instant calculateDeadline(Instant createdAt, TicketKind kind){
        return createdAt.plus(kind.getSlaDuration());
    }
    public Duration calculateRemainingTime(Ticket ticket, Instant now){
        Instant deadline = ticket.getDeadline();
        if(ticket.getStatus() == TicketStatus.RESOLU || ticket.getStatus() == TicketStatus.CLOS){
            return Duration.between(ticket.getResolvedAt(),deadline);
        }
        return Duration.between(now,deadline);
    }
    public SlaSnapshot.SlaState determineSlaState(Ticket ticket, Instant now) {

        Duration slaDuration = ticket.getSlaDuration();
        Duration riskThreshold = slaDuration.dividedBy(5);
        Duration remainingTime = calculateRemainingTime(ticket, now);

        if (ticket.getStatus() == TicketStatus.RESOLU
                || ticket.getStatus() == TicketStatus.CLOS) {

            if (remainingTime.isNegative()) {
                return SlaSnapshot.SlaState.DEPASSE;
            }

            return SlaSnapshot.SlaState.RESPECTE;
        }

        if (remainingTime.isNegative()) {
            return SlaSnapshot.SlaState.DEPASSE;
        }

        if (!remainingTime.isZero()
                && remainingTime.compareTo(riskThreshold) <= 0) {
            return SlaSnapshot.SlaState.A_RISQUE;
        }

        return SlaSnapshot.SlaState.NORMAL;
    }
    public boolean isAtRisk(Ticket ticket, Instant now) {
        return determineSlaState(ticket, now) == SlaSnapshot.SlaState.A_RISQUE;
    }
    public boolean isOverdue(Ticket ticket, Instant now) {
        if (ticket.getStatus() == TicketStatus.RESOLU
                || ticket.getStatus() == TicketStatus.CLOS) {
            return false;
        }
        return determineSlaState(ticket, now) == SlaSnapshot.SlaState.DEPASSE;
    }
    public SlaSnapshot getSlaSnapshot(Ticket ticket, Instant now){
        SlaSnapshot snapshot = new SlaSnapshot(ticket.getId(),ticket.getSlaDuration(),calculateRemainingTime(ticket,now),ticket.getDeadline(),determineSlaState(ticket,now));
        return snapshot;
    }
    public SlaMetrics calculateMetrics(List<Ticket> tickets,Instant now) {
        long totalTickets = tickets.size();
        long openTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.OUVERT).count(); // drtha bch n7sb chhal mn ticket ouvert
        long inProgressTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.EN_COURS).count(); // bch nhsb chhal mn ticket en cours
        long resolvedTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.RESOLU).count();
        long overdueTickets = tickets.stream().filter(ticket -> isOverdue(ticket, now)).count();
        long atRiskTickets = tickets.stream().filter(ticket -> isAtRisk(ticket, now)).count();
        long completedTickets = tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.CLOS || ticket.getStatus() == TicketStatus.RESOLU).count();
        long compliantTickets = tickets.stream().filter(ticket -> determineSlaState(ticket, now) == SlaSnapshot.SlaState.RESPECTE).count();
        if (completedTickets != 0) {
            double SlaCompliance = ((double)( compliantTickets / completedTickets)) * 100;
            SlaMetrics Metrics = new SlaMetrics(totalTickets, openTickets, inProgressTickets, resolvedTickets, overdueTickets, atRiskTickets, SlaCompliance);
            return Metrics;
        } else {
            SlaMetrics Metrics = new SlaMetrics(totalTickets, openTickets, inProgressTickets, resolvedTickets, overdueTickets, atRiskTickets, 0);
            return Metrics;
        }

    }
}
