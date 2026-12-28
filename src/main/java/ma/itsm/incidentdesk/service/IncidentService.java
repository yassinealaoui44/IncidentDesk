package ma.itsm.incidentdesk.service;

import ma.itsm.incidentdesk.exception.*;
import ma.itsm.incidentdesk.model.*;
import ma.itsm.incidentdesk.model.dto.*;
import ma.itsm.incidentdesk.repository.*;

import java.time.Instant;
import java.util.List;

public class IncidentService {

    private final TicketRepository ticketRepository;
    private final TechnicianRepository technicianRepository;
    private final SlaService slaService;
    private final SlaAlertRepository slaAlertRepository;

    public IncidentService(
            TicketRepository ticketRepository,
            TechnicianRepository technicianRepository,
            SlaService slaService,
            SlaAlertRepository slaAlertRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.technicianRepository = technicianRepository;
        this.slaService = slaService;
        this.slaAlertRepository = slaAlertRepository;
    }

    public Ticket createTicket(
            String title,
            String description,
            TicketKind kind
    ) {
        requireShortText(title, "Title");
        requireText(description, "Description");

        if (kind == null) {
            throw new IllegalArgumentException("Ticket kind is required");
        }

        Instant createdAt = Instant.now();

        Instant deadline =
                slaService.calculateDeadline(createdAt, kind);

        Ticket ticket = new Ticket(
                title,
                description,
                kind,
                createdAt,
                deadline
        );

        return ticketRepository.save(ticket);
    }

    public Ticket findTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    public List<Ticket> findAllTickets() {
        return ticketRepository.findAll();
    }

    public Ticket updateTicket(
            Long id,
            String title,
            String description
    ) {
        requireShortText(title, "Title");
        requireText(description, "Description");

        Ticket ticket = findTicketById(id);

        ticket.setTitle(title);
        ticket.setDescription(description);

        return ticketRepository.save(ticket);
    }

    public Ticket assignTechnician(
            Long ticketId,
            Long technicianId
    ) {
        Ticket ticket = findTicketById(ticketId);

        if (ticket.getStatus() == TicketStatus.RESOLU
                || ticket.getStatus() == TicketStatus.CLOS) {
            throw new IllegalStateException(
                    "Cannot assign a completed ticket"
            );
        }

        Technician technician =
                findTechnicianById(technicianId);

        if (!technician.isAvailable()) {
            throw new TechnicianUnavailableException(technicianId);
        }

        ticket.setTechnician(technician);

        return ticketRepository.save(ticket);
    }

    public Ticket changeTicketStatus(
            Long ticketId,
            TicketStatus requestedStatus
    ) {
        Ticket ticket = findTicketById(ticketId);

        TicketStatus currentStatus = ticket.getStatus();

        if (!isValidTransition(currentStatus, requestedStatus)) {
            throw new InvalidTicketStateException(
                    currentStatus,
                    requestedStatus
            );
        }

        ticket.setStatus(requestedStatus);

        if (requestedStatus == TicketStatus.RESOLU) {
            ticket.setResolvedAt(Instant.now());
        }

        return ticketRepository.save(ticket);
    }

    private boolean isValidTransition(
            TicketStatus currentStatus,
            TicketStatus requestedStatus
    ) {
        return switch (currentStatus) {
            case OUVERT ->
                    requestedStatus == TicketStatus.EN_COURS;

            case EN_COURS ->
                    requestedStatus == TicketStatus.RESOLU;

            case RESOLU ->
                    requestedStatus == TicketStatus.CLOS;

            case CLOS -> false;
        };
    }

    public List<Ticket> findTicketsByTechnician(Long technicianId) {
        return ticketRepository.findByTechnician(technicianId);
    }

    public List<Ticket> filterTickets(
            Class<? extends TicketKind> kind,
            TicketStatus status,
            TicketKind.Priority priority
    ) {
        return ticketRepository.findAll()
                .stream()
                .filter(ticket ->
                        kind == null || kind.isInstance(ticket.getKind()))
                .filter(ticket ->
                        status == null || ticket.getStatus() == status)
                .filter(ticket ->
                        priority == null || ticket.getPriority() == priority)
                .toList();
    }

    public Technician createTechnician(
            String firstName,
            String lastName,
            String email,
            String specialty
    ) {
        requireShortText(firstName, "First name");
        requireShortText(lastName, "Last name");
        requireShortText(email, "Email");
        requireShortText(specialty, "Specialty");

        Technician technician = new Technician(
                firstName,
                lastName,
                email,
                specialty
        );

        return technicianRepository.save(technician);
    }

    public Technician findTechnicianById(Long id) {
        return technicianRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Technician with ID " + id + " was not found"
                ));
    }

    public List<Technician> findAllTechnicians() {
        return technicianRepository.findAll();
    }

    public Technician updateTechnician(
            Long id,
            String firstName,
            String lastName,
            String email,
            String specialty,
            boolean available
    ) {
        requireShortText(firstName, "First name");
        requireShortText(lastName, "Last name");
        requireShortText(email, "Email");
        requireShortText(specialty, "Specialty");

        Technician technician = findTechnicianById(id);

        technician.setFirstName(firstName);
        technician.setLastName(lastName);
        technician.setEmail(email);
        technician.setSpecialty(specialty);
        technician.setAvailable(available);

        return technicianRepository.save(technician);
    }

    public Technician setTechnicianAvailability(
            Long id,
            boolean available
    ) {
        Technician technician = findTechnicianById(id);

        technician.setAvailable(available);

        return technicianRepository.save(technician);
    }

    public boolean deleteTechnician(Long id) {

        if (!ticketRepository.findByTechnician(id).isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete a technician referenced by tickets"
            );
        }

        return technicianRepository.deleteById(id);
    }

    public List<SlaAlert> findAllAlerts() {
        return slaAlertRepository.findAll();
    }

    public SlaSnapshot getSlaSnapshot(Long ticketId, Instant now) {
        Ticket ticket = findTicketById(ticketId);

        return slaService.getSlaSnapshot(ticket, now);
    }

    public SlaMetrics getDashboardMetrics(Instant now) {
        return slaService.calculateMetrics(
                ticketRepository.findAll(),
                now
        );
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be blank"
            );
        }
    }

    private void requireShortText(String value, String fieldName) {
        requireText(value, fieldName);

        if (value.length() > 255) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed 255 characters"
            );
        }
    }
}