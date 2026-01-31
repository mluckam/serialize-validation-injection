package com.example.serialization.validation.injection.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.BuilderBasedDeserializer;
import jakarta.validation.*;

import java.io.IOException;
import java.io.Serial;
import java.util.Set;

public class BuilderBasedDeserializerWithValidation extends BuilderBasedDeserializer {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient Validator validator;

    protected BuilderBasedDeserializerWithValidation(
        BuilderBasedDeserializer builderBasedDeserializer) {
        super(builderBasedDeserializer);
        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            validator = validatorFactory.getValidator();
        }
    }

    @Override
    public Object deserialize(JsonParser jsonParser, DeserializationContext deserializationContext)
        throws IOException {
        Object instance = super.deserialize(jsonParser, deserializationContext);
        validate(instance);
        return instance;
    }

    private <T> void validate(T object) {
        Set<ConstraintViolation<T>> violations = validator.validate(object);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
