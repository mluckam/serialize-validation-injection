package com.example.serialize.validation.injection.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.io.Serial;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ser.ValueSerializerModifier;
import tools.jackson.databind.ser.bean.BeanSerializerBase;

public class BeanSerializerModifierWithValidation extends ValueSerializerModifier {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient Validator validator;

    public BeanSerializerModifierWithValidation() {
        super();
        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            validator = validatorFactory.getValidator();
        }
    }

    @Override
    public ValueSerializer<?> modifySerializer(SerializationConfig serializationConfig,
                                               BeanDescription.Supplier beanDescriptionSupplier,
                                               ValueSerializer<?> serializer) {
        if(serializer instanceof BeanSerializerBase) {
            return new DelegatingSerializerWithValidation(serializer, validator);
        }

        return serializer;
    }
}
