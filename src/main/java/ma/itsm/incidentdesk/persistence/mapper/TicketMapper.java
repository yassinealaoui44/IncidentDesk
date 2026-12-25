package ma.itsm.incidentdesk.persistence.mapper;

import ma.itsm.incidentdesk.model.*;
import ma.itsm.incidentdesk.persistence.entity.TechnicianEntity;
import ma.itsm.incidentdesk.persistence.entity.TicketEntity;

public final class TicketMapper {
    private TicketMapper(){}

    public static String kindToString(TicketKind kind) {
        if (kind instanceof CriticalIncident)
            return "CRITICAL_INCIDENT";
        else if (kind instanceof ScheduledMaintenance)
            return "SCHEDULED_MAINTENANCE";
        else if (kind instanceof ServiceRequest)
            return "SERVICE_REQUEST";
        else
            throw new IllegalArgumentException("Unknown ticket kind: " + kind);
    }
    public static TicketKind stringToKind(String kind){
        switch(kind){
            case "CRITICAL_INCIDENT":
                return new CriticalIncident();
            case "SCHEDULED_MAINTENANCE":
                return new ScheduledMaintenance();
            case "SERVICE_REQUEST":
                return new ServiceRequest();
            default:
                throw new IllegalArgumentException("Unknown ticket kind: " + kind);
        }
    }
    public static Technician toTechnicianModel(TechnicianEntity entity){
        if(entity == null)
            return null;
        Technician technician = new Technician(entity.getId(),entity.getFirstName(), entity.getLastName(), entity.getEmail(), entity.getSpecialty(), entity.isAvailable());
        return technician;
    }
    public static TechnicianEntity toTechnicianEntity(Technician technician){
        if(technician == null) return null;
        TechnicianEntity entity = new TechnicianEntity();
        entity.setAvailable(technician.isAvailable());
        entity.setEmail(technician.getEmail());
        entity.setFirstName(technician.getFirstName());
        entity.setLastName(technician.getLastName());
        entity.setId(technician.getId());
        entity.setSpecialty(technician.getSpecialty());
        return entity;
    }
    public static Ticket toTicketModel(TicketEntity entity){
        if(entity == null) return null;
        Ticket ticket = new Ticket(entity.getId(), entity.getTitle(), entity.getDescription(),stringToKind(entity.getKind()),entity.getStatus(),entity.getCreatedAt(),entity.getDeadline(),entity.getResolvedAt(),toTechnicianModel(entity.getTechnician()));
        return ticket;
    }
    public static TicketEntity toTicketEntity(Ticket ticket, TechnicianEntity technician){
        if(ticket == null) return null;
        TicketEntity entity = new TicketEntity();
        entity.setCreatedAt(ticket.getCreatedAt());
        entity.setDeadline(ticket.getDeadline());
        entity.setDescription(ticket.getDescription());
        entity.setId(ticket.getId());
        entity.setKind(kindToString(ticket.getKind()));
        entity.setTechnician(technician);
        entity.setStatus(ticket.getStatus());
        entity.setTitle(ticket.getTitle());
        entity.setResolvedAt(ticket.getResolvedAt());
        return entity;
    }
}
