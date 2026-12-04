package soa.lab.labwork_service.model.spec;

import java.util.List;

import soa.lab.labwork_service.model.entity.LabworkEntity;

public class LabworkSpecs {

	public static final SpecsProvider<LabworkEntity> specsProvider = new SpecsProvider<>(
			List.of("name", "difficulty", "discipline.name"),
			List.of("id", "coordinates.x", "coordinates.y", "minimalPoint", "averagePoint"), List.of("creationDate"));

}
