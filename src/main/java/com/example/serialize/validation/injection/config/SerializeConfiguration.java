package com.example.serialize.validation.injection.config;

import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class SerializeConfiguration {

    private static final String VALIDATION_DESERIALIZE = "validation-deserialize";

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
                .build();
    }

    private SimpleModule getValidationDeserialize() {
        SimpleModule validationModule = new SimpleModule(VALIDATION_DESERIALIZE);
        validationModule.setDeserializerModifier(new BeanDeserializerModifierWithValidation());
        return validationModule;
    }
}
