package soa.lab.labwork_service.model.spec;

import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;

import jakarta.persistence.criteria.Path;
import lombok.RequiredArgsConstructor;
import soa.lab.labwork_service.exception.HttpStatusException;

@RequiredArgsConstructor
public class SpecsProvider<T> {

	final List<String> stringFields;

	final List<String> numericFields;

	final List<String> dateTimeFields;

	ZonedDateTime zonedDateTimeValue;

	public Specification<T> applySpec(String field, String op, String value) {
		if (!stringFields.contains(field) && !numericFields.contains(field) && !dateTimeFields.contains(field))
			throw new HttpStatusException(HttpStatus.BAD_REQUEST,
					List.of(String.format("Field %s is not supported", field)));

		if (numericFields.contains(field) && !value.matches("[+-]?\\d+(\\.\\d+)?"))
			throw new HttpStatusException(HttpStatus.BAD_REQUEST,
					List.of(String.format("Provided non numeric value for a numeric field", field)));

		if (dateTimeFields.contains(field)) {
			try {
				zonedDateTimeValue = ZonedDateTime.parse(value);
			}
			catch (DateTimeParseException e) {
				throw new HttpStatusException(HttpStatus.BAD_REQUEST,
						List.of(String.format("%s is not a vaild date time", value)));
			}
		}

		switch (op) {
			case "=" -> {
				if (dateTimeFields.contains(field) && zonedDateTimeValue != null)
					return (root, query, cb) -> cb.equal(resolvePath(root, field), zonedDateTimeValue);
				else
					return (root, query, cb) -> cb.equal(resolvePath(root, field), value);
			}

			case "~" -> {
				if (stringFields.contains(field))
					return (root, query, cb) -> cb.like(resolvePath(root, field), String.format("%%%s%%", value));
				else
					throw new HttpStatusException(HttpStatus.BAD_REQUEST,
							List.of(String.format("Field %s does not support matcher %s", field, op)));
			}

			case ">" -> {
				if (numericFields.contains(field))
					return (root, query, cb) -> cb.greaterThan(resolvePath(root, field), value);
				else if (dateTimeFields.contains(field) && zonedDateTimeValue != null)
					return (root, query, cb) -> cb.greaterThan(resolvePath(root, field), zonedDateTimeValue);
				else
					throw new HttpStatusException(HttpStatus.BAD_REQUEST,
							List.of(String.format("Field %s does not support matcher %s", field, op)));
			}

			case ">=" -> {
				if (numericFields.contains(field))
					return (root, query, cb) -> cb.greaterThanOrEqualTo(resolvePath(root, field), value);
				else if (dateTimeFields.contains(field) && zonedDateTimeValue != null)
					return (root, query, cb) -> cb.greaterThanOrEqualTo(resolvePath(root, field), zonedDateTimeValue);
				else
					throw new HttpStatusException(HttpStatus.BAD_REQUEST,
							List.of(String.format("Field %s does not support matcher %s", field, op)));
			}

			case "<" -> {
				if (numericFields.contains(field))
					return (root, query, cb) -> cb.lessThan(resolvePath(root, field), value);
				else if (dateTimeFields.contains(field) && zonedDateTimeValue != null)
					return (root, query, cb) -> cb.lessThan(resolvePath(root, field), zonedDateTimeValue);
				else
					throw new HttpStatusException(HttpStatus.BAD_REQUEST,
							List.of(String.format("Field %s does not support matcher %s", field, op)));
			}

			case "<=" -> {
				if (numericFields.contains(field))
					return (root, query, cb) -> cb.lessThanOrEqualTo(resolvePath(root, field), value);
				else if (dateTimeFields.contains(field) && zonedDateTimeValue != null)
					return (root, query, cb) -> cb.lessThanOrEqualTo(resolvePath(root, field), zonedDateTimeValue);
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
