package soa.lab.labwork_service.model.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import soa.lab.labwork_service.model.entity.DisciplineEntity;

public interface DisciplineRepository
		extends JpaRepository<DisciplineEntity, String>, JpaSpecificationExecutor<DisciplineEntity> {

}
