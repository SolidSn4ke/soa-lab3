package soa.lab.labwork_service.model.dto.labworks;

import java.time.ZonedDateTime;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import soa.lab.labwork_service.model.dto.coordinates.CoordinatesDto;
import soa.lab.labwork_service.model.dto.disciplines.DisciplineDto;
import soa.lab.labwork_service.model.dto.enums.Difficulty;
import soa.lab.labwork_service.model.xml.adapter.ZonedDateTimeAdapter;

@Getter
@Setter
@XmlRootElement(name = "LabWork")
@XmlAccessorType(XmlAccessType.FIELD)
@NoArgsConstructor
public class LabworkDto {

	private Integer id;

	private String name;

	private CoordinatesDto coordinates;

	@XmlJavaTypeAdapter(ZonedDateTimeAdapter.class)
	private ZonedDateTime creationDate;

	private Long minimalPoint;

	private Long averagePoint;

	private Difficulty difficulty;

	private DisciplineDto discipline;

}
