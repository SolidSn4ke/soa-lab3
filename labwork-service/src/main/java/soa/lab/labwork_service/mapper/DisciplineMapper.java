package soa.lab.labwork_service.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import soa.lab.labwork_service.model.dto.disciplines.CreateDisciplineRequest;
import soa.lab.labwork_service.model.dto.disciplines.DisciplineDto;
import soa.lab.labwork_service.model.dto.disciplines.PatchDisciplineRequest;
import soa.lab.labwork_service.model.entity.DisciplineEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DisciplineMapper {

	DisciplineDto toDto(DisciplineEntity entity);

	@Mapping(target = "version", ignore = true)
	@Mapping(target = "labworks", ignore = true)
	DisciplineEntity toEntity(CreateDisciplineRequest dto);

	@Mapping(target = "version", ignore = true)
	@Mapping(target = "labworks", ignore = true)
	void updateFromPut(CreateDisciplineRequest req, @MappingTarget DisciplineEntity entity);

	@Mapping(target = "version", ignore = true)
	@Mapping(target = "labworks", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateFromPatch(PatchDisciplineRequest req, @MappingTarget DisciplineEntity entity);

}
