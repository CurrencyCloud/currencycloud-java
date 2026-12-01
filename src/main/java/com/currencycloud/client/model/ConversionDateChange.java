package com.currencycloud.client.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConversionDateChange implements Entity {

    private String id;
    private String conversionId;
    private BigDecimal amount;
    private String currency;
    private Date newConversionDate;
    private Date newSettlementDate;
    private Date oldConversionDate;
    private Date oldSettlementDate;
    private Date eventDateTime;

    protected ConversionDateChange() { }

    private ConversionDateChange(String id, Date newSettlementDate) {
        this.id = id;
        this.newSettlementDate = newSettlementDate;
    }

    public static ConversionDateChange create() {
        return new ConversionDateChange();
    }

    public static ConversionDateChange create(String id, Date newSettlementDate) {
        return new ConversionDateChange(id, newSettlementDate);
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getConversionId() {
        return conversionId;
    }

    public void setConversionId(String conversionId) {
        this.conversionId = conversionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Date getNewConversionDate() {
        return newConversionDate;
    }

    public void setNewConversionDate(Date newConversionDate) {
        this.newConversionDate = newConversionDate;
    }

    public Date getNewSettlementDate() {
        return newSettlementDate;
    }

    public void setNewSettlementDate(Date newSettlementDate) {
        this.newSettlementDate = newSettlementDate;
    }

    public Date getOldConversionDate() {
        return oldConversionDate;
    }

    public void setOldConversionDate(Date oldConversionDate) {
        this.oldConversionDate = oldConversionDate;
    }

    public Date getOldSettlementDate() {
        return oldSettlementDate;
    }

    public void setOldSettlementDate(Date oldSettlementDate) {
        this.oldSettlementDate = oldSettlementDate;
    }

    public Date getEventDateTime() {
        return eventDateTime;
    }

    public void setEventDateTime(Date eventDateTime) {
        this.eventDateTime = eventDateTime;
    }

    @Override
    public String toString() {
        final ObjectMapper objectMapper = ToStringMappers.WITH_DATES;

        Map<String, Object> map = new HashMap<>();
        map.put("conversionId", conversionId);
        map.put("amount", amount);
        map.put("currency", currency);
        map.put("newConversionDate", newConversionDate);
        map.put("newSettlementDate", newSettlementDate);
        map.put("oldConversionDate", oldConversionDate);
        map.put("oldSettlementDate", oldSettlementDate);
        map.put("eventDateTime", eventDateTime);

        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return String.format("{\"error\": \"%s\"}", e.getMessage());
        }
    }
}
