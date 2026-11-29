package soa.lab.labwork_service.model.dto.disciplines;

import java.math.BigInteger;

import jakarta.validation.constraints.Max;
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

@Getter
@Setter
@XmlRootElement(name = "Discipline")
@XmlAccessorType(XmlAccessType.FIELD)
@NoArgsConstructor
public class CreateDisciplineRequest {

	@NotBlank
	@Size(max = 255, message = "Name must not exceed 255 characters")
	private String name;

	@NotNull
	@Min(value = Long.MIN_VALUE, message = "exceeds Long capacity")
	@Max(value = Long.MAX_VALUE, message = "exceeds Long capacity")
	private BigInteger labsCount;

}
