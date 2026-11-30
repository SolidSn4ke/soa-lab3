package soa.lab.labwork_service.rest;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import soa.lab.labwork_service.model.PageInfo;
import soa.lab.labwork_service.model.dto.enums.Difficulty;
import soa.lab.labwork_service.model.dto.labworks.BatchAssignRequestBody;
import soa.lab.labwork_service.model.dto.labworks.CreateLabworkRequest;
import soa.lab.labwork_service.model.dto.labworks.LabworkDto;
import soa.lab.labwork_service.model.dto.labworks.PatchLabworkRequest;
import soa.lab.labwork_service.service.LabworkService;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
@RequestMapping("/labworks")
public class LabworkController {

	final LabworkService labworkService;

	// TODO: creationDate spec
	@GetMapping(produces = { MediaType.APPLICATION_XML_VALUE })
	public PageInfo<LabworkDto> getLabworks(Pageable pageable, @RequestParam(defaultValue = "") List<String> search) {
		return labworkService.getAll(pageable, search);
	}

	@PostMapping(consumes = { MediaType.APPLICATION_XML_VALUE }, produces = { MediaType.APPLICATION_XML_VALUE })
	public LabworkDto createLabwork(@RequestBody @Valid CreateLabworkRequest requestBody) {
		return labworkService.create(requestBody);
	}

	@DeleteMapping(produces = { MediaType.APPLICATION_XML_VALUE })
	public void deleteOneLabworkByDifficulty(@RequestParam Difficulty difficulty) {
		labworkService.deleteByDifficulty(difficulty);
	}

	@GetMapping(path = "/{id}", produces = { MediaType.APPLICATION_XML_VALUE })
	public LabworkDto getLabwork(@PathVariable Integer id) {
		return labworkService.getById(id);
	}

	@PutMapping(path = "/{id}", consumes = { MediaType.APPLICATION_XML_VALUE },
			produces = { MediaType.APPLICATION_XML_VALUE })
	public LabworkDto updateLabwork(@PathVariable Integer id, @RequestBody @Valid CreateLabworkRequest requestBody) {
		return labworkService.update(id, requestBody);
	}

	@PatchMapping(path = "/{id}", consumes = { MediaType.APPLICATION_XML_VALUE },
			produces = { MediaType.APPLICATION_XML_VALUE })
	public LabworkDto partiallyUpdateLabwork(@PathVariable Integer id,
			@RequestBody @Valid PatchLabworkRequest requestBody) {
		return labworkService.partialUpdate(id, requestBody);
	}

	@DeleteMapping(path = "/{id}", produces = { MediaType.APPLICATION_XML_VALUE })
	public void deleteLabworkById(@PathVariable Integer id) {
		labworkService.delete(id);
	}

	@PostMapping("/batch")
	public void batchAssign(@RequestBody @Valid BatchAssignRequestBody requestBody) {
		labworkService.batchAssign(requestBody.getDisciplineId(), requestBody.getLabworkIds());
	}

}
