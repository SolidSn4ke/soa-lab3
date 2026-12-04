package soa.lab.labwork_service.model.spec;

import java.util.List;

import soa.lab.labwork_service.model.entity.DisciplineEntity;

public class DisciplineSpecs {

	public static final SpecsProvider<DisciplineEntity> specsProvider = new SpecsProvider<>(List.of("name"),
			List.of("labsCount"), List.of());

}
