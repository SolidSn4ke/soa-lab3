package soa.lab.labwork_service.model.dto.coordinates;

import java.math.BigDecimal;
import java.math.BigInteger;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@XmlRootElement(name = "coordinates")
@XmlAccessorType(XmlAccessType.FIELD)
@NoArgsConstructor
public class CreateCoordinatesRequest {

	@NotNull
	@Min(value = -718, message = "must be greater than or equal to -718")
	@Max(value = Long.MAX_VALUE, message = "exceeds Long capacity")
	private BigInteger x;

	@NotNull
	@DecimalMax(value = "3.4028235E38", message = "exceeds Float capacity")
	@DecimalMin(value = "-3.4028235E38", message = "exceeds Float capacity")
	private BigDecimal y;

}
