package ma.itsm.incidentdesk.model;
import java.time.Duration;
import java.time.Instant;
public class Ticket {
    private Long id;
    private String title;
    private String description;
    private TicketKind kind;
    private TicketStatus status;
    private Instant createdAt;
    private Instant deadline;
    private Instant resolvedAt;
    private Technician technician;

    public Ticket(Long id,String title,String description,TicketKind kind,TicketStatus status,Instant createdAt,Instant deadline,Instant resolvedAt,Technician technician){
       this.id = id;
       this.title = title;
       this.description = description;
       this.kind = kind;
       this.status = status;
       this.createdAt = createdAt;
       this.deadline = deadline;
       this.resolvedAt = resolvedAt;
       this.technician = technician;
    }
    public Ticket(String title,String description,TicketKind kind,Instant createdAt,Instant deadline){
        this(null,title,description,kind,TicketStatus.OUVERT,createdAt,deadline,null,null);
    }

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

    public TicketKind getKind() {
        return kind;
    }

    public void setKind(TicketKind kind) {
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

    public Technician getTechnician() {
        return technician;
    }

    public void setTechnician(Technician technician) {
        this.technician = technician;
    }
    public TicketKind.Priority getPriority(){
        return kind.getPriority();
    }
    public Duration getSlaDuration(){
        return kind.getSlaDuration();
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", kind=" + kind +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", deadline=" + deadline +
                ", resolvedAt=" + resolvedAt +
                ", technician=" + technician +
                '}';
    }
}
