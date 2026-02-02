package com.example.serialize.validation.injection.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

public class SerializeConfiguration {

    private static final String VALIDATION_DESERIALIZE = "validation-deserialize";
    private static final String VALIDATION_SERIALIZE = "validation-serialize";

    private final Validator validator;

    /**
     * Default constructor for {@link SerializeConfiguration}.
     */
    //visible for testing
    SerializeConfiguration() {
        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            validator = validatorFactory.getValidator();
        }
    }

    public SerializeConfiguration(Validator validator) {
        this.validator = validator;
    }

    public JsonMapper getJsonMapper() {
        return JsonMapper.builder()
                .addModule(getValidationDeserialize())
                .addModule(getValidationSerialize())
                .build();
    }

    private SimpleModule getValidationDeserialize() {
        SimpleModule validationModule = new SimpleModule(VALIDATION_DESERIALIZE);
        validationModule.setDeserializerModifier(new BeanDeserializerModifierWithValidation());
        return validationModule;
    }

    private SimpleModule getValidationSerialize() {
        SimpleModule validationModule = new SimpleModule(VALIDATION_SERIALIZE);
        validationModule.setSerializerModifier(new BeanSerializerModifierWithValidation());
        return validationModule;
    }
}
