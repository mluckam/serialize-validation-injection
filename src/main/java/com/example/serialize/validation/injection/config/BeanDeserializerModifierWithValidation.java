package com.example.serialize.validation.injection.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.io.Serial;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.deser.ValueDeserializerModifier;
import tools.jackson.databind.deser.bean.BeanDeserializer;
import tools.jackson.databind.deser.bean.BeanDeserializerBase;
import tools.jackson.databind.deser.bean.BuilderBasedDeserializer;

public class BeanDeserializerModifierWithValidation extends ValueDeserializerModifier {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient Validator validator;

    /**
     * Default constructor for {@link BeanDeserializerModifierWithValidation}.
     */
    public BeanDeserializerModifierWithValidation() {
        super();
        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            validator = validatorFactory.getValidator();
        }
    }

    @Override
    public ValueDeserializer<?> modifyDeserializer(DeserializationConfig deserializationConfig,
                                                   BeanDescription.Supplier beanDescriptionSupplier,
                                                   ValueDeserializer<?> deserializer) {
        if (deserializer instanceof BeanDeserializerBase) {
            return new DelegatingDeserializerWithValidation(deserializer, validator);
        }

        return deserializer;
    }

}