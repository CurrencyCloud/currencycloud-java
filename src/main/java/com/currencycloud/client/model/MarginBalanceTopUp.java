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
public class MarginBalanceTopUp {

    private String accountId;
    private String currency;
    private BigDecimal transferredAmount;
    private Date transferCompletedAt;

    public String getAccountId() {
        return accountId;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getTransferredAmount() {
        return transferredAmount;
    }

    public Date getTransferCompletedAt() {
        return transferCompletedAt;
    }

    @Override
    public String toString() {
        final ObjectMapper objectMapper = ToStringMappers.WITH_DATES;

        Map<String, Object> map = new HashMap<>();
        map.put("accountId", accountId);
        map.put("currency", currency);
        map.put("transferredAmount", transferredAmount);
        map.put("transferCompletedAt", transferCompletedAt);

        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return String.format("{\"error\": \"%s\"}", e.getMessage());
        }
    }
}
