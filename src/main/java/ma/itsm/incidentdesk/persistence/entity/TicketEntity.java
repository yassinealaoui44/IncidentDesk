package ma.itsm.incidentdesk.persistence.entity;

import jakarta.persistence.*;
import ma.itsm.incidentdesk.model.TicketKind;
import ma.itsm.incidentdesk.model.TicketStatus;

import java.time.Instant;

@Entity
@Table(name="tickets")
public class TicketEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="title",nullable = false)
    private String title;

    @Column(name="description",columnDefinition = "TEXT",nullable = false)
    private String description;

    @Column(name="kind",nullable = false)
    private String kind;

    @Enumerated(EnumType.STRING)
    @Column(name="status",nullable = false)
    private TicketStatus status;

    @Column(name="created_at",nullable = false)
    private Instant createdAt;

    @Column(name="deadline",nullable = false)
    private Instant deadline;

    @Column(name="resolved_at",nullable = true)
    private Instant resolvedAt;

    @ManyToOne
    @JoinColumn(name = "technician_id")
    private TechnicianEntity technician;

    public TicketEntity(){}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getDeadline() {
        return deadline;
    }

    public void setDeadline(Instant deadline) {
        this.deadline = deadline;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public TechnicianEntity getTechnician() {
        return technician;
    }

    public void setTechnician(TechnicianEntity technician) {
        this.technician = technician;
    }
}
