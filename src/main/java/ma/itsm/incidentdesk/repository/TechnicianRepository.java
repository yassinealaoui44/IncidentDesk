package ma.itsm.incidentdesk.repository;

import jakarta.persistence.EntityManager;
import ma.itsm.incidentdesk.model.Technician;
import ma.itsm.incidentdesk.persistence.JpaManager;
import ma.itsm.incidentdesk.persistence.entity.TechnicianEntity;
import ma.itsm.incidentdesk.persistence.mapper.TicketMapper;

import java.util.List;
import java.util.Optional;

public class TechnicianRepository {
        public Technician save(Technician technician){ // had lmethode kadir update w create f database
            TechnicianEntity entity = TicketMapper.toTechnicianEntity(technician);
           return JpaManager.inTransaction(em -> {
               if(entity.getId() == null){
                   em.persist(entity);
                   return TicketMapper.toTechnicianModel(entity);
               }else {
                   TechnicianEntity updatedEntity = em.merge(entity);
                   return TicketMapper.toTechnicianModel(updatedEntity);
               }
           });
        }
        public Optional<Technician> findById(Long id){
            try(EntityManager em = JpaManager.createEntityManager()){
                TechnicianEntity entity = em.find(TechnicianEntity.class, id);
                return Optional.ofNullable(TicketMapper.toTechnicianModel(entity));
            }
        }
        public List<Technician> findAll(){
            List<TechnicianEntity> entities = JpaManager.inTransaction(em -> em.createQuery("SELECT t FROM TechnicianEntity t ORDER BY t.id" , TechnicianEntity.class).getResultList());
            List <Technician> technicians = entities.stream().map(entity -> TicketMapper.toTechnicianModel(entity)).toList();
            return technicians;
        }
        public boolean deleteById(Long id){
               return JpaManager.inTransaction(em -> {
                    TechnicianEntity entity = em.find(TechnicianEntity.class,id);
                    if(entity == null) return false;
                    else{
                        em.remove(entity);
                    return true;
                    }
                });
        }
}
