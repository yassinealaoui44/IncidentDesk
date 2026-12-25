package ma.itsm.incidentdesk.persistence.entity;

import jakarta.persistence.*;
import ma.itsm.incidentdesk.model.dto.SlaAlert;

import java.time.Instant;

@Entity
@Table(
        name = "sla_alerts",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"ticket_id", "type"}
        )
)
public class SlaAlertEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private TicketEntity ticket;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private SlaAlert.AlertType type;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "message", columnDefinition = "TEXT", nullable = false)
    private String message;

    public SlaAlertEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TicketEntity getTicket() {
        return ticket;
    }

    public void setTicket(TicketEntity ticket) {
        this.ticket = ticket;
    }

    public SlaAlert.AlertType getType() {
        return type;
    }

    public void setType(SlaAlert.AlertType type) {
        this.type = type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}