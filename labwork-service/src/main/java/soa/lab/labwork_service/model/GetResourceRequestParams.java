package soa.lab.labwork_service.model;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.ws.rs.DefaultValue;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetResourceRequestParams {

	@DefaultValue("0")
	@Min(0)
	Integer page;

	@DefaultValue("20")
	@Min(1)
	Integer size;

	List<String> sort;

	List<String> search;

}