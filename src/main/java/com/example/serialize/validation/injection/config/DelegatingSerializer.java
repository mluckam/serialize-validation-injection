package com.example.serialize.validation.injection.config;

import java.util.Iterator;
import java.util.Set;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.jsonFormatVisitors.JsonFormatVisitorWrapper;
import tools.jackson.databind.jsontype.TypeSerializer;
import tools.jackson.databind.ser.PropertyWriter;
import tools.jackson.databind.ser.std.StdSerializer;
import tools.jackson.databind.util.NameTransformer;

public abstract class DelegatingSerializer
    extends StdSerializer<Object> {

    protected final ValueSerializer<Object> _delegatee;

    /*
    /**********************************************************************
    /* Construction
    /**********************************************************************
     */
    public DelegatingSerializer(ValueSerializer<?> delegatee) {

        super((Class<Object>) delegatee.handledType());
        _delegatee = (ValueSerializer<Object>) delegatee;
    }

    /*
    /**********************************************************************
    /* Abstract methods to implement
    /**********************************************************************
     */

    //see replaceDelegatee for need to have Object instead of '?'
    protected abstract ValueSerializer<Object> newDelegatingInstance(ValueSerializer<?> newDelegatee);

    /*
    /**********************************************************************
    /* Overridden methods for contextualization, resolving
    /**********************************************************************
     */

    @Override
    public void resolve(SerializationContext ctxt) {
        if (_delegatee != null) {
            _delegatee.resolve(ctxt);
        }
    }

    @Override
    public ValueSerializer<?> createContextual(SerializationContext ctxt,
                                               BeanProperty property)
    {
        ValueSerializer<?> del = ctxt.handleSecondaryContextualization(_delegatee,
            property);
        if (del == _delegatee) {
            return this;
        }
        return newDelegatingInstance(del);
    }

    @Override
    public ValueSerializer<Object> unwrappingSerializer(NameTransformer unwrapper) {
        ValueSerializer<?> unwrapping = _delegatee.unwrappingSerializer(unwrapper);
        if (unwrapping == _delegatee) {
            return this;
        }
        return newDelegatingInstance(unwrapping);
    }

    // StdDeserializer.replaceDelegate returns ValueDeserializer<?>, why does
    // StdSerializer.replaceDelegate return ValueSerializer<T>
    @Override
    public ValueSerializer<Object> replaceDelegatee(ValueSerializer<?> delegatee)
    {
        if (delegatee == _delegatee) {
            return this;
        }
        return newDelegatingInstance(delegatee);
    }

    /*
    /**********************************************************************
    /* Overridden serialization methods
    /**********************************************************************
     */

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializationContext provider)
        throws JacksonException {
        _delegatee.serialize(value, gen, provider);
    }

    @Override
    public void serializeWithType(Object value, JsonGenerator gen, SerializationContext ctxt,
                                  TypeSerializer typeSer) {
        _delegatee.serializeWithType(value, gen, ctxt, typeSer);
    }

    /*
    /**********************************************************************
    /* Overridden other methods
    /**********************************************************************
     */

    @Override
    public ValueSerializer<?> withFilterId(Object filterId) {
        return _delegatee.withFilterId(filterId);
    }

    @Override
    public ValueSerializer<?> withIgnoredProperties(Set<String> ignoredProperties) {
        return _delegatee.withIgnoredProperties(ignoredProperties);
    }

    @Override
    public Class<?> handledType() { return _delegatee.handledType(); }

    @Override
    public boolean usesObjectId() { return _delegatee.usesObjectId(); }

    @Override
    public boolean isUnwrappingSerializer() { return _delegatee.isUnwrappingSerializer(); }

    @Override
    public ValueSerializer<?> getDelegatee() { return _delegatee; }

    @Override
    public Iterator<PropertyWriter> properties() { return _delegatee.properties(); }

    @Override
    public boolean isEmpty(SerializationContext ctxt, Object value) { return _delegatee.isEmpty(ctxt, value); }

    @Override
    public void acceptJsonFormatVisitor(JsonFormatVisitorWrapper visitor, JavaType type) {
        _delegatee.acceptJsonFormatVisitor(visitor, type);
    }
}
