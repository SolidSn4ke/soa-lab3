package soa.lab.labwork_service.model.dto.labworks;

import java.math.BigInteger;

import jakarta.validation.constraints.Max;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import soa.lab.labwork_service.model.dto.coordinates.CreateCoordinatesRequest;

@Getter
@Setter
@XmlRootElement(name = "LabWork")
@XmlAccessorType(XmlAccessType.FIELD)
@NoArgsConstructor
@ToString
public class CreateLabworkRequest {

	@NotBlank
	@Size(max = 255, message = "Name must not exceed 255 characters")
	private String name;

	@Valid
	@NotNull
	private CreateCoordinatesRequest coordinates;

	@NotNull
	@Min(value = 1)
	@Max(value = Long.MAX_VALUE, message = "exceeds Long capacity")
	private BigInteger minimalPoint;

	@Min(value = 1)
	@Max(value = Long.MAX_VALUE, message = "exceeds Long capacity")
	private BigInteger averagePoint;

	@Size(max = 255, message = "Difficulty must not exceed 255 characters")
	private String difficulty;

	@NotBlank
	private String disciplineId;

}
