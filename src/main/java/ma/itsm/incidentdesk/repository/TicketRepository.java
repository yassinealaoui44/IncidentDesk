package ma.itsm.incidentdesk.repository;

import jakarta.persistence.EntityManager;
import ma.itsm.incidentdesk.model.Ticket;
import ma.itsm.incidentdesk.model.TicketStatus;
import ma.itsm.incidentdesk.persistence.JpaManager;
import ma.itsm.incidentdesk.persistence.entity.TechnicianEntity;
import ma.itsm.incidentdesk.persistence.entity.TicketEntity;
import ma.itsm.incidentdesk.persistence.mapper.TicketMapper;

import java.util.List;
import java.util.Optional;

public class TicketRepository {

    public Ticket save(Ticket ticket) {
        return JpaManager.inTransaction(em -> {

            TechnicianEntity technicianEntity = null;

            if (ticket.getTechnician() != null) {

                Long technicianId = ticket.getTechnician().getId();

                if (technicianId == null) {
                    throw new IllegalArgumentException(
                            "Technician ID is missing"
                    );
                }

                technicianEntity = em.find(
                        TechnicianEntity.class, technicianId
                );

                if (technicianEntity == null) {
                    throw new IllegalArgumentException(
                            "Technician not found: " + technicianId
                    );
                }
            }

            TicketEntity entity =
                    TicketMapper.toTicketEntity(ticket, technicianEntity);

            if (entity.getId() == null) {
                em.persist(entity);
                return TicketMapper.toTicketModel(entity);
            } else {
                TicketEntity updatedEntity = em.merge(entity);
                return TicketMapper.toTicketModel(updatedEntity);
            }
        });
    }

    public Optional<Ticket> findById(Long id) {
        try (EntityManager em = JpaManager.createEntityManager()) {

            TicketEntity entity = em.find(TicketEntity.class, id);

            return Optional.ofNullable(
                    TicketMapper.toTicketModel(entity)
            );
        }
    }

    public List<Ticket> findAll() {
        return JpaManager.inTransaction(em ->
                em.createQuery(
                                "SELECT t FROM TicketEntity t ORDER BY t.id",
                                TicketEntity.class
                        )
                        .getResultList()
                        .stream()
                        .map(TicketMapper::toTicketModel)
                        .toList()
        );
    }

    public List<Ticket> findByTechnician(Long technicianId) {
        return JpaManager.inTransaction(em ->
                em.createQuery(
                                "SELECT t FROM TicketEntity t WHERE t.technician.id = :technicianId",
                                TicketEntity.class
                        )
                        .setParameter("technicianId", technicianId)
                        .getResultList()
                        .stream()
                        .map(TicketMapper::toTicketModel)
                        .toList()
        );
    }

    public List<Ticket> findActiveTickets() {
        return JpaManager.inTransaction(em ->
                em.createQuery(
                                "SELECT t FROM TicketEntity t WHERE t.status = :open OR t.status = :inProgress",
                                TicketEntity.class
                        )
                        .setParameter("open", TicketStatus.OUVERT)
                        .setParameter("inProgress", TicketStatus.EN_COURS)
                        .getResultList()
                        .stream()
                        .map(TicketMapper::toTicketModel)
                        .toList()
        );
    }

    public boolean deleteById(Long id) {
        return JpaManager.inTransaction(em -> {

            TicketEntity entity = em.find(TicketEntity.class, id);

            if (entity == null) {
                return false;
            }

            em.remove(entity);
            return true;
        });
    }
}