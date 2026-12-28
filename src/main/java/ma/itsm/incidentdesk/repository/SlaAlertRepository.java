package ma.itsm.incidentdesk.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import ma.itsm.incidentdesk.model.TicketStatus;
import ma.itsm.incidentdesk.model.dto.SlaAlert;
import ma.itsm.incidentdesk.persistence.JpaManager;
import ma.itsm.incidentdesk.persistence.entity.SlaAlertEntity;
import ma.itsm.incidentdesk.persistence.entity.TicketEntity;

import java.util.List;

public class SlaAlertRepository {

    public boolean saveIfAbsent(SlaAlert alert) {
        return JpaManager.inTransaction(em -> {

            TicketEntity ticket = em.find(
                    TicketEntity.class,
                    alert.ticketId(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (ticket == null) {
                return false;
            }

            if (ticket.getStatus() == TicketStatus.RESOLU
                    || ticket.getStatus() == TicketStatus.CLOS) {
                return false;
            }

            if (exists(em, alert.ticketId(), alert.type())) {
                return false;
            }

            SlaAlertEntity entity = new SlaAlertEntity();

            entity.setTicket(ticket);
            entity.setType(alert.type());
            entity.setCreatedAt(alert.createdAt());
            entity.setMessage(alert.message());

            em.persist(entity);

            return true;
        });
    }

    private boolean exists(EntityManager em, Long ticketId,
                           SlaAlert.AlertType type) {

        Long count = em.createQuery(
                        "SELECT COUNT(a) FROM SlaAlertEntity a " +
                                "WHERE a.ticket.id = :ticketId AND a.type = :type",
                        Long.class
                )
                .setParameter("ticketId", ticketId)
                .setParameter("type", type)
                .getSingleResult();

        return count > 0;
    }

    public boolean existsByTicketIdAndType(
            Long ticketId, SlaAlert.AlertType type) {

        try (EntityManager em = JpaManager.createEntityManager()) {
            return exists(em, ticketId, type);
        }
    }

    public List<SlaAlert> findAll() {
        return JpaManager.inTransaction(em ->
                em.createQuery(
                                "SELECT a FROM SlaAlertEntity a ORDER BY a.createdAt DESC",
                                SlaAlertEntity.class
                        )
                        .getResultList()
                        .stream()
                        .map(this::toModel)
                        .toList()
        );
    }

    public List<SlaAlert> findByTicketId(Long ticketId) {
        return JpaManager.inTransaction(em ->
                em.createQuery(
                                "SELECT a FROM SlaAlertEntity a WHERE a.ticket.id = :ticketId",
                                SlaAlertEntity.class
                        )
                        .setParameter("ticketId", ticketId)
                        .getResultList()
                        .stream()
                        .map(this::toModel)
                        .toList()
        );
    }

    private SlaAlert toModel(SlaAlertEntity entity) {
        return new SlaAlert(
                entity.getId(),
                entity.getTicket().getId(),
                entity.getType(),
                entity.getCreatedAt(),
                entity.getMessage()
        );
    }
}