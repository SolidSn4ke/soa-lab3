package soa.lab.labwork_service.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import soa.lab.labwork_service.model.dto.labworks.CreateLabworkRequest;
import soa.lab.labwork_service.model.dto.labworks.LabworkDto;
import soa.lab.labwork_service.model.dto.labworks.PatchLabworkRequest;
import soa.lab.labwork_service.model.entity.LabworkEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LabworkMapper {

	LabworkDto toDto(LabworkEntity entity);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "version", ignore = true)
	@Mapping(target = "creationDate", ignore = true)
	@Mapping(target = "discipline", ignore = true)
	@Mapping(target = "difficulty", ignore = true)
	LabworkEntity toEntity(CreateLabworkRequest dto);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "creationDate", ignore = true)
	@Mapping(target = "version", ignore = true)
	@Mapping(target = "discipline", ignore = true)
	@Mapping(target = "difficulty", ignore = true)
	void updateFromPut(CreateLabworkRequest req, @MappingTarget LabworkEntity entity);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "version", ignore = true)
	@Mapping(target = "creationDate", ignore = true)
	@Mapping(target = "discipline", ignore = true)
	@Mapping(target = "difficulty", ignore = true)
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateFromPatch(PatchLabworkRequest req, @MappingTarget LabworkEntity entity);

}
