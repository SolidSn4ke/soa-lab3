package soa.lab.labwork_service.model.dto.enums;

import java.util.Arrays;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlEnumValue;
import jakarta.xml.bind.annotation.XmlType;

@XmlType
@XmlEnum(String.class)
public enum Difficulty {

	@XmlEnumValue("EASY")
	EASY,

	@XmlEnumValue("NORMAL")
	NORMAL,

	@XmlEnumValue("VERY_HARD")
	VERY_HARD,

	@XmlEnumValue("IMPOSSIBLE")
	IMPOSSIBLE,

	@XmlEnumValue("HOPELESS")
	HOPELESS;

	public static boolean isValidDifficultyIgnoreCase(String value) {
		if (value == null) {
			return false;
		}
		return Arrays.stream(Difficulty.values()).anyMatch(difficulty -> difficulty.name().equalsIgnoreCase(value));
	}

}
