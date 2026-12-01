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
public class Currency {

    private String code;
    private Integer decimalPlaces;
    private String name;
    private Boolean onlineTrading;
    private Boolean canBuy;
    private Boolean canSell;

    public String getCode() {
        return code;
    }

    public Integer getDecimalPlaces() {
        return decimalPlaces;
    }

    public String getName() {
        return name;
    }

    public Boolean getOnlineTrading() {
        return onlineTrading;
    }

    public Boolean getCanBuy() {
        return canBuy;
    }

    public Boolean getCanSell() {
        return canSell;
    }

    @Override
    public String toString() {
        final ObjectMapper objectMapper = ToStringMappers.WITH_DATES;

        Map<String, Object> map = new HashMap<>();
        map.put("code", code);
        map.put("decimalPlaces", decimalPlaces);
        map.put("name", name);
        map.put("onlineTrading", onlineTrading);
        map.put("canBuy", canBuy);
        map.put("canSell", canSell);

        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return String.format("{\"error\": \"%s\"}", e.getMessage());
        }
    }
}
