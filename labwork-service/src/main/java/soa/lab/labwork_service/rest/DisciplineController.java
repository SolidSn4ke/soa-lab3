package soa.lab.labwork_service.rest;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import soa.lab.labwork_service.model.PageInfo;
import soa.lab.labwork_service.model.dto.disciplines.CreateDisciplineRequest;
import soa.lab.labwork_service.model.dto.disciplines.DisciplineDto;
import soa.lab.labwork_service.model.dto.disciplines.PatchDisciplineRequest;
import soa.lab.labwork_service.service.DisciplineService;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequiredArgsConstructor
@RequestMapping("/disciplines")
public class DisciplineController {

	final DisciplineService disciplineService;

	@GetMapping(produces = { MediaType.APPLICATION_XML_VALUE })
	public PageInfo<DisciplineDto> getDisciplines(Pageable pageable,
			@RequestParam(defaultValue = "") List<String> search) {
		return disciplineService.getAll(pageable, search);
	}

	@PostMapping(consumes = { MediaType.APPLICATION_XML_VALUE }, produces = { MediaType.APPLICATION_XML_VALUE })
	public DisciplineDto createDiscipline(@RequestBody @Valid CreateDisciplineRequest requestBody) {
		return disciplineService.create(requestBody);
	}

	@GetMapping(path = "/{id}", produces = { MediaType.APPLICATION_XML_VALUE })
	public DisciplineDto getMethodName(@PathVariable String id) {
		return disciplineService.getById(id);
	}

	@PutMapping(path = "/{id}", produces = { MediaType.APPLICATION_XML_VALUE },
			consumes = { MediaType.APPLICATION_XML_VALUE })
	public DisciplineDto updateDiscipline(@PathVariable String id,
			@RequestBody @Valid CreateDisciplineRequest requestBody) {
		return disciplineService.update(id, requestBody);
	}

	@PatchMapping(path = "/{id}", produces = { MediaType.APPLICATION_XML_VALUE },
			consumes = { MediaType.APPLICATION_XML_VALUE })
	public DisciplineDto partiallyUpdateDiscipline(@PathVariable String id,
			@RequestBody @Valid PatchDisciplineRequest requestBody) {
		return disciplineService.partialUpdate(id, requestBody);
	}

	@DeleteMapping(path = "/{id}", produces = { MediaType.APPLICATION_XML_VALUE })
	public void deleteDisciplineById(@PathVariable String id) {
		disciplineService.delete(id);
	}

}
