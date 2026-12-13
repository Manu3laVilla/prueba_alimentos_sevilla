package com.empresa.solicitudes.common;

import java.time.Instant;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class InstantStringConverter implements AttributeConverter<Instant, String> {

	@Override
	public String convertToDatabaseColumn(Instant attribute) {
		if (attribute == null) {
			return null;
		}
		return attribute.toString();
	}

	@Override
	public Instant convertToEntityAttribute(String dbData) {
		if (dbData == null) {
			return null;
		}
		return Instant.parse(dbData);
	}

}