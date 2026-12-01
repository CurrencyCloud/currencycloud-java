package com.currencycloud.client;

import com.currencycloud.client.model.Beneficiary;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static com.currencycloud.client.DeserialisationTest.readJson;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class WrapIfDirtyProxyReuseTest {

    @Test
    public void updateProxiesShareOneClassAndExposeOnlyTheirOwnChanges() throws Exception {
        Beneficiary first = readJson(Beneficiary.class);
        first.setEmail("first@example.com");
        Beneficiary second = readJson(Beneficiary.class);
        second.setEmail("second@example.com");

        Beneficiary firstUpdate = CurrencyCloudClient.wrapIfDirty(first, Beneficiary.class);
        Beneficiary secondUpdate = CurrencyCloudClient.wrapIfDirty(second, Beneficiary.class);

        assertSame("one update proxy class per entity type", firstUpdate.getClass(), secondUpdate.getClass());
        assertEquals("first@example.com", firstUpdate.getEmail());
        assertEquals("second@example.com", secondUpdate.getEmail());
        assertEquals(first.getId(), firstUpdate.getId());
        assertNull("unchanged properties are not sent", firstUpdate.getName());
    }

    @Test
    public void updateProxySerializesOnlyTheIdAndChangedFields() throws Exception {
        Beneficiary beneficiary = readJson(Beneficiary.class);
        beneficiary.setEmail("changed@example.com");

        Beneficiary update = CurrencyCloudClient.wrapIfDirty(beneficiary, Beneficiary.class);
        JsonNode json = new ObjectMapper().readTree(new ObjectMapper().writeValueAsString(update));

        Set<String> fields = new HashSet<>();
        json.fieldNames().forEachRemaining(fields::add);
        assertEquals(new HashSet<>(Arrays.asList("id", "email")), fields);
        assertEquals("changed@example.com", json.get("email").asText());
    }
}
