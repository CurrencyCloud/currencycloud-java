package com.currencycloud.client.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.util.HashMap;
import java.util.Map;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentPurposeCode {

    private String currency;
    private String entityType;
    private String purposeCode;
    private String purposeDescription;
    private String bankAccountCountry;

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getPurposeCode() {
        return purposeCode;
    }

    public void setPurposeCode(String purposeCode) {
        this.purposeCode = purposeCode;
    }

    public String getPurposeDescription() {
        return purposeDescription;
    }

    public void setPurposeDescription(String purposeDescription) {
        this.purposeDescription = purposeDescription;
    }

    public String getBankAccountCountry() {
        return bankAccountCountry;
    }

    public void setBankAccountCountry(String bankAccountCountry) {
        this.bankAccountCountry = bankAccountCountry;
    }

    @Override
    public String toString() {
        final ObjectMapper objectMapper = ToStringMappers.WITH_DATES;

        Map<String, Object> map = new HashMap<>();
        map.put("bankAccountCountry", bankAccountCountry);
        map.put("currency", currency);
        map.put("entityType", entityType);
        map.put("purposeCode", purposeCode);
        map.put("purposeDescription", purposeDescription);

        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return String.format("{\"error\": \"%s\"}", e.getMessage());
        }
    }
}
