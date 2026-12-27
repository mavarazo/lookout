package io.github.mavarazo.lookout.tmdb.model;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

import java.time.LocalDate;

public final class LenientLocalDateDeserializer extends ValueDeserializer<LocalDate> {

    @Override
    public LocalDate deserialize(final JsonParser p, final DeserializationContext ctxt) throws JacksonException {
        final String value = p.getValueAsString();
        return value == null || value.isBlank() ? null : LocalDate.parse(value);
    }
}
