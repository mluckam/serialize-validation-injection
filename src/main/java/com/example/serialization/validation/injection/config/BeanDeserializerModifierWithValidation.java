package com.example.serialization.validation.injection.config;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.BeanDeserializer;
import com.fasterxml.jackson.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.databind.deser.BuilderBasedDeserializer;

import java.io.Serial;

public class BeanDeserializerModifierWithValidation extends BeanDeserializerModifier {

    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    public JsonDeserializer<?> modifyDeserializer(DeserializationConfig deserializationConfig,
                                                  BeanDescription beanDescription,
                                                  JsonDeserializer<?> jsonDeserializer) {
        if (jsonDeserializer instanceof BeanDeserializer beanDeserializer) {
            return new BeanDeserializerWithValidation(beanDeserializer);
        }
        if (jsonDeserializer instanceof BuilderBasedDeserializer builderBasedDeserializer) {
            return new BuilderBasedDeserializerWithValidation(builderBasedDeserializer);
        }

        return jsonDeserializer;
    }
}