package com.example.serialize.validation.injection.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.jsontype.TypeSerializer;

public class DelegatingSerializerWithValidation  extends DelegatingSerializer {

    private final transient Validator validator;

    public DelegatingSerializerWithValidation(ValueSerializer<?> delegatee, Validator validator) {
        super(delegatee);
        this.validator = validator;
    }

    @Override
    protected ValueSerializer<Object> newDelegatingInstance(ValueSerializer<?> newDelegatee) {
        return new DelegatingSerializerWithValidation(newDelegatee, validator);
    }

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializationContext provider)
        throws JacksonException {
        validate(value);
        super.serialize(value, gen, provider);
    }

    @Override
    public void serializeWithType(Object value, JsonGenerator gen, SerializationContext ctxt,
                                  TypeSerializer typeSer) {
        validate(value);
        super.serializeWithType(value, gen, ctxt, typeSer);
    }

    private <T> void validate(T object) {
        Set<ConstraintViolation<T>> violations = validator.validate(object);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
