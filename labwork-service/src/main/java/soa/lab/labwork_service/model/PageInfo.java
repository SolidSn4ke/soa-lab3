package soa.lab.labwork_service.model;

import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlElements;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import soa.lab.labwork_service.model.dto.disciplines.DisciplineDto;
import soa.lab.labwork_service.model.dto.labworks.LabworkDto;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement(name = "PageInfo")
@XmlAccessorType(XmlAccessType.FIELD)
public class PageInfo<T> {

	@XmlElementWrapper(name = "items")
	@XmlElements({ @XmlElement(name = "item", type = DisciplineDto.class),
			@XmlElement(name = "item", type = LabworkDto.class) })
	List<T> items;

	Integer page;

	Integer size;

	Long totalPages;

	Long totalElements;

}
