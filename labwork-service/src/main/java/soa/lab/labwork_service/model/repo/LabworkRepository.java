package soa.lab.labwork_service.model.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import soa.lab.labwork_service.model.dto.enums.Difficulty;
import soa.lab.labwork_service.model.entity.DisciplineEntity;
import soa.lab.labwork_service.model.entity.LabworkEntity;

public interface LabworkRepository
		extends JpaRepository<LabworkEntity, Integer>, JpaSpecificationExecutor<LabworkEntity> {

	@Override
	@Query("select l from LabworkEntity l join fetch l.discipline where l.id = :id")
	Optional<LabworkEntity> findById(Integer id);

	@Query("select l from LabworkEntity l join fetch l.discipline where l.id in :ids")
	List<LabworkEntity> findByIds(List<Integer> ids, Limit limit);

	@Query("update LabworkEntity l set l.discipline = :newDiscipline where l.discipline.name = :oldName")
	int reassignDiscipline(String oldName, DisciplineEntity newDiscipline);

	List<LabworkEntity> findByDifficulty(Difficulty difficulty, Limit limit);

}
