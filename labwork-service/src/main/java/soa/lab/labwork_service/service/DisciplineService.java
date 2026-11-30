package soa.lab.labwork_service.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import soa.lab.labwork_service.exception.HttpStatusException;
import soa.lab.labwork_service.mapper.DisciplineMapper;
import soa.lab.labwork_service.model.PageInfo;
import soa.lab.labwork_service.model.dto.disciplines.CreateDisciplineRequest;
import soa.lab.labwork_service.model.dto.disciplines.DisciplineDto;
import soa.lab.labwork_service.model.dto.disciplines.PatchDisciplineRequest;
import soa.lab.labwork_service.model.entity.DisciplineEntity;
import soa.lab.labwork_service.model.repo.DisciplineQueryRepository;
import soa.lab.labwork_service.model.repo.DisciplineRepository;
import soa.lab.labwork_service.model.repo.LabworkRepository;
import soa.lab.labwork_service.model.spec.DisciplineSpecs;

@Service
@RequiredArgsConstructor
public class DisciplineService {

	final DisciplineMapper mapper;

	final DisciplineRepository disciplineRepo;

	final LabworkRepository labworkRepo;

	final DisciplineQueryRepository disciplineQueryRepo;

	private static final Pattern FILTER_PATTERN = Pattern.compile("^(name|labsCount)(>=|<=|=|~|>|<)(.*)$");

	public PageInfo<DisciplineDto> getAll(Pageable pageable, List<String> filters) {

		List<Specification<DisciplineEntity>> specifications = new ArrayList<>();

		filters.forEach(s -> {
			Matcher matcher = FILTER_PATTERN.matcher(s.trim());

			if (matcher.matches() && !matcher.group(3).isBlank()) {
				String field = matcher.group(1);
				String op = matcher.group(2);
				String value = matcher.group(3);

				specifications.add(DisciplineSpecs.specsProvider.applySpec(field, op, value));
			}
		});

		Page<DisciplineEntity> page = disciplineRepo.findAll(Specification.allOf(specifications), pageable);
		long totalPages = page.getTotalPages();

		return PageInfo.<DisciplineDto>builder()
			.items(page.stream().map(mapper::toDto).toList())
			.page(pageable.getPageNumber())
			.size(pageable.getPageSize())
			.totalPages(totalPages)
			.totalElements(page.getTotalElements())
			.build();
	}

	public DisciplineDto getById(String id) {
		DisciplineEntity discipline = disciplineRepo.findById(id)
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Discipline '%s' was not found", id))));
		return mapper.toDto(discipline);
	}

	@Transactional
	public DisciplineDto create(CreateDisciplineRequest req) {
		if (disciplineRepo.findById(req.getName()).isPresent()) {
			throw new HttpStatusException(HttpStatus.CONFLICT,
					List.of(String.format("Discipline '%s' already exists", req.getName())));
		}

		DisciplineEntity discipline = mapper.toEntity(req);
		discipline = disciplineRepo.save(discipline);
		return mapper.toDto(discipline);
	}

	@Transactional
	public DisciplineDto update(String id, CreateDisciplineRequest req) {
		DisciplineEntity discipline = disciplineRepo.findById(id)
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Discipline '%s' was not found", id))));

		if (discipline.getName().equals(req.getName())) {
			mapper.updateFromPut(req, discipline);
			discipline = disciplineRepo.save(discipline);
			return mapper.toDto(discipline);
		}

		if (disciplineRepo.findById((req.getName())).isPresent()) {
			throw new HttpStatusException(HttpStatus.CONFLICT,
					List.of(String.format("Discipline '%s' already exists", req.getName())));
		}

		DisciplineEntity newDiscipline = mapper.toEntity(req);
		return mapper.toDto(renameDiscipline(discipline, newDiscipline));
	}

	@Transactional
	public DisciplineDto partialUpdate(String id, PatchDisciplineRequest req) {
		DisciplineEntity discipline = disciplineRepo.findById(id)
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Discipline '%s' was not found", id))));

		if (req.getName() == null || discipline.getName().equals(req.getName())) {
			mapper.updateFromPatch(req, discipline);
			discipline = disciplineRepo.save(discipline);
			return mapper.toDto(discipline);
		}

		if (disciplineRepo.findById((req.getName())).isPresent()) {
			throw new HttpStatusException(HttpStatus.CONFLICT,
					List.of(String.format("Discipline '%s' already exists", req.getName())));
		}

		DisciplineEntity newDiscipline = new DisciplineEntity();
		newDiscipline.setName(req.getName());
		newDiscipline
			.setLabsCount(req.getLabsCount() != null ? req.getLabsCount().longValueExact() : discipline.getLabsCount());

		return mapper.toDto(renameDiscipline(discipline, newDiscipline));
	}

	private DisciplineEntity renameDiscipline(DisciplineEntity discipline, DisciplineEntity newDiscipline) {
		newDiscipline = disciplineRepo.save(newDiscipline);
		labworkRepo.reassignDiscipline(discipline.getName(), newDiscipline);
		disciplineRepo.delete(discipline);
		return newDiscipline;
	}

	@Transactional
	public void delete(String id) {
		disciplineRepo.findById(id)
			.orElseThrow(() -> new HttpStatusException(HttpStatus.NOT_FOUND,
					List.of(String.format("Discipline '%s' was not found", id))));
		disciplineRepo.deleteById(id);
	}

}
