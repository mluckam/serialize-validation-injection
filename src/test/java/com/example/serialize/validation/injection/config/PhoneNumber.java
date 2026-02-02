package com.example.serialize.validation.injection.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import jakarta.validation.constraints.NotEmpty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;


@JsonDeserialize(builder = PhoneNumber.Builder.class)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class PhoneNumber {
    @NotEmpty
    private String countryCode;
    @NotEmpty
    private String number;

    private PhoneNumber() {
    }

    public PhoneNumber(PhoneNumber phoneNumber) {
        this.countryCode = phoneNumber.countryCode;
        this.number = phoneNumber.number;
    }

    public static PhoneNumber.Builder builder() {
        return new PhoneNumber.Builder();
    }

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class Builder {
        private final PhoneNumber
            phoneNumber = new PhoneNumber();

        public PhoneNumber.Builder countryCode(
            String countryCode) {
            phoneNumber.countryCode = countryCode;
            return this;
        }

        public PhoneNumber.Builder number(String number) {
            phoneNumber.number = number;
            return this;
        }

        public PhoneNumber build() {
            return new PhoneNumber(phoneNumber);
        }
    }
}
