package soa.lab.labwork_service.service;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import soa.lab.labwork_service.exception.HttpStatusException;
import soa.lab.labwork_service.mapper.LabworkMapper;
import soa.lab.labwork_service.model.PageInfo;
import soa.lab.labwork_service.model.dto.enums.Difficulty;
import soa.lab.labwork_service.model.dto.labworks.CreateLabworkRequest;
import soa.lab.labwork_service.model.dto.labworks.LabworkDto;
import soa.lab.labwork_service.model.dto.labworks.PatchLabworkRequest;
import soa.lab.labwork_service.model.entity.DisciplineEntity;
import soa.lab.labwork_service.model.entity.LabworkEntity;
import soa.lab.labwork_service.model.repo.DisciplineRepository;
import soa.lab.labwork_service.model.repo.LabworkRepository;
import soa.lab.labwork_service.model.spec.LabworkSpecs;

@Service
@RequiredArgsConstructor
public class LabworkService {

	final LabworkMapper mapper;

	final LabworkRepository labworkRepo;

	final DisciplineRepository disciplineRepo;

	private static final Pattern FILTER_PATTERN = Pattern.compile("^([A-Za-z][A-Za-z0-9.]*)(>=|<=|=|~|>|<)(.+)$");

	public PageInfo<LabworkDto> getAll(Pageable pageable, List<String> filters) {

		List<Specification<LabworkEntity>> specifications = new ArrayList<>();

		filters.forEach(s -> {
			Matcher matcher = FILTER_PATTERN.matcher(s.trim());

			if (matcher.matches() && !matcher.group(3).isBlank()) {
				String field = matcher.group(1);
				String op = matcher.group(2);
				String value = matcher.group(3);

				specifications.add(LabworkSpecs.specsProvider.applySpec(field, op, value));
			}
		});

		Page<LabworkEntity> page = labworkRepo.findAll(Specification.allOf(specifications), pageable);
		long totalPages = page.getTotalPages();

		return PageInfo.<LabworkDto>builder()
			.items(page.stream().map(mapper::toDto).toList())
			.page(pageable.getPageNumber())
			.size(pageable.getPageSize())
			.totalPages(totalPages)
			.totalElements(page.getTotalElements())
			.build();
	}

	public LabworkDto getById(Integer id) {
		LabworkEntity entity = labworkRepo.findById(id)
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Labwork with id '%s' was not found", id))));
		return mapper.toDto(entity);
	}

	@Transactional
	public LabworkDto create(CreateLabworkRequest req) {
		DisciplineEntity discipline = disciplineRepo.findById(req.getDisciplineId())
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Discipline '%s' was not found", req.getDisciplineId()))));
		LabworkEntity entity = mapper.toEntity(req);

		setDifficultyIfValid(entity, req.getDifficulty());
		entity.setCreationDate(ZonedDateTime.now());
		entity.setDiscipline(discipline);
		entity = labworkRepo.save(entity);
		return mapper.toDto(entity);
	}

	@Transactional
	public LabworkDto update(Integer id, CreateLabworkRequest req) {
		LabworkEntity entity = labworkRepo.findById(id)
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Labwork with id '%s' was not found", id))));
		DisciplineEntity discipline = disciplineRepo.findById(req.getDisciplineId())
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Discipline '%s' was not found", req.getDisciplineId()))));

		mapper.updateFromPut(req, entity);
		setDifficultyIfValid(entity, req.getDifficulty());
		entity.setDiscipline(discipline);
		entity = labworkRepo.save(entity);
		return mapper.toDto(entity);
	}

	@Transactional
	public LabworkDto partialUpdate(Integer id, PatchLabworkRequest req) {
		LabworkEntity entity = labworkRepo.findById(id)
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Labwork with id '%s' was not found", id))));
		mapper.updateFromPatch(req, entity);
		if (req.getDisciplineId() != null && !req.getDisciplineId().isBlank()) {
			DisciplineEntity discipline = disciplineRepo.findById(req.getDisciplineId())
				.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
						List.of(String.format("Discipline '%s' was not found", req.getDisciplineId()))));
			entity.setDiscipline(discipline);
		}
		setDifficultyIfValid(entity, req.getDifficulty());
		entity = labworkRepo.save(entity);
		return mapper.toDto(entity);
	}

	@Transactional
	public void delete(Integer id) {
		labworkRepo.deleteById(id);
	}

	@Transactional
	public void deleteByDifficulty(Difficulty difficulty) {
		List<LabworkEntity> list = labworkRepo.findByDifficulty(difficulty, Limit.of(1));
		if (!list.isEmpty()) {
			labworkRepo.delete(list.get(0));
		}
	}

	@Transactional
	public void batchAssign(String disciplineId, List<Integer> labworkIds) {
		DisciplineEntity discipline = disciplineRepo.findById(disciplineId)
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Discipline '%s' was not found", disciplineId))));
		List<LabworkEntity> labworks = labworkRepo.findByIds(labworkIds, Limit.of(labworkIds.size()));
		if (labworks.size() != labworkIds.size()) {
			throw new HttpStatusException(HttpStatus.NOT_FOUND,
					labworkIds.stream()
						.filter(id -> labworkRepo.findById(id).isPresent())
						.map(id -> String.format("Labwork with id=%d was not found", id))
						.toList());
		}
		for (LabworkEntity labwork : labworks) {
			labwork.setDiscipline(discipline);
			labworkRepo.save(labwork);
		}
	}

	private void setDifficultyIfValid(LabworkEntity entity, String difficulty) {
		if (difficulty != null && !difficulty.isBlank() && Difficulty.isValidDifficultyIgnoreCase(difficulty)) {
			entity.setDifficulty(Difficulty.valueOf(difficulty.toUpperCase()));
		}
		else {
			if (difficulty != null && !difficulty.isBlank()) {
				throw new HttpStatusException(HttpStatus.BAD_REQUEST,
						List.of(String.format("Invalid difficulty value '%s'", difficulty)));
			}
			entity.setDifficulty(null);
		}
	}

}
