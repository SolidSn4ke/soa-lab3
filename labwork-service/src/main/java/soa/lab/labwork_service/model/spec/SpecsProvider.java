package soa.lab.labwork_service.model.spec;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;

import jakarta.persistence.criteria.Path;
import lombok.AllArgsConstructor;
import soa.lab.labwork_service.exception.HttpStatusException;

@AllArgsConstructor
public class SpecsProvider<T> {

	List<String> STRING_FIELDS;

	List<String> NUMERIC_FIELDS;

	public Specification<T> applySpec(String field, String op, String value) {
		if (!STRING_FIELDS.contains(field) && !NUMERIC_FIELDS.contains(field))
			throw new HttpStatusException(HttpStatus.BAD_REQUEST,
					List.of(String.format("Field %s is not supported", field)));

		if (NUMERIC_FIELDS.contains(field) && !value.matches("[+-]?\\d+(\\.\\d+)?"))
			throw new HttpStatusException(HttpStatus.BAD_REQUEST,
					List.of(String.format("Provided non numeric value for a numeric field", field)));

		switch (op) {
			case "=" -> {
				return (root, query, cb) -> cb.equal(resolvePath(root, field), value);
			}

			case "~" -> {
				if (STRING_FIELDS.contains(field))
					return (root, query, cb) -> cb.like(resolvePath(root, field), String.format("%%%s%%", value));
				else
					throw new HttpStatusException(HttpStatus.BAD_REQUEST,
							List.of(String.format("Field %s does not support matcher %s", field, op)));
			}

			case ">" -> {
				if (NUMERIC_FIELDS.contains(field))
					return (root, query, cb) -> cb.greaterThan(resolvePath(root, field), value);
				else
					throw new HttpStatusException(HttpStatus.BAD_REQUEST,
							List.of(String.format("Field %s does not support matcher %s", field, op)));
			}

			case ">=" -> {
				if (NUMERIC_FIELDS.contains(field))
					return (root, query, cb) -> cb.greaterThanOrEqualTo(resolvePath(root, field), value);
				else
					throw new HttpStatusException(HttpStatus.BAD_REQUEST,
							List.of(String.format("Field %s does not support matcher %s", field, op)));
			}

			case "<" -> {
				if (NUMERIC_FIELDS.contains(field))
					return (root, query, cb) -> cb.lessThan(resolvePath(root, field), value);
				else
					throw new HttpStatusException(HttpStatus.BAD_REQUEST,
							List.of(String.format("Field %s does not support matcher %s", field, op)));
			}

			case "<=" -> {
				if (NUMERIC_FIELDS.contains(field))
					return (root, query, cb) -> cb.lessThanOrEqualTo(resolvePath(root, field), value);
				else
					throw new HttpStatusException(HttpStatus.BAD_REQUEST,
							List.of(String.format("Field %s does not support matcher %s", field, op)));
			}

			default -> throw new HttpStatusException(HttpStatus.BAD_REQUEST,
					List.of("Unsupported matcher for field " + field));
		}
	}

	private static <V> Path<V> resolvePath(Path<?> root, String field) {
		String[] segments = field.split("\\.", -1);
		Path<?> path = root;
		for (int i = 0; i < segments.length - 1; i++) {
			path = path.get(segments[i]);
		}
		return path.get(segments[segments.length - 1]);
	}

}
