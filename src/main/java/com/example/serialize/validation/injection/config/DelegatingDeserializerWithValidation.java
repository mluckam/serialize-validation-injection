package com.example.serialize.validation.injection.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.deser.std.DelegatingDeserializer;

public class DelegatingDeserializerWithValidation extends DelegatingDeserializer {

    private final transient Validator validator;

    protected DelegatingDeserializerWithValidation(ValueDeserializer<?> delegate,
                                                   Validator validator) {
        super(delegate);
        this.validator = validator;
    }

    @Override
    protected ValueDeserializer<?> newDelegatingInstance(ValueDeserializer<?> newDelegate) {
        return new DelegatingDeserializerWithValidation(newDelegate, validator);
    }

    @Override
    public Object deserialize(JsonParser jsonParser,
                              DeserializationContext deserializationContext) {
        Object instance = super.deserialize(jsonParser, deserializationContext);
        validate(instance);
        return instance;
    }

    @Override
    public Object deserialize(JsonParser jsonParser, DeserializationContext deserializationContext,
                              Object bean) {
        Object instance = super.deserialize(jsonParser, deserializationContext, bean);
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