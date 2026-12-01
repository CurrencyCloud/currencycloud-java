package com.currencycloud.client.dirty;

import com.currencycloud.client.model.Account;
import com.currencycloud.client.model.Beneficiary;
import com.currencycloud.client.model.Contact;
import com.currencycloud.client.model.Entity;
import com.currencycloud.client.model.Payer;
import com.currencycloud.client.model.Payment;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.util.Converter;
import org.junit.Test;

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

/**
 * The proxies must look exactly like the plain entities to Jackson and to callers, for every model
 * that uses dirty tracking.
 */
public class ProxyJacksonTest {

    /** Same JSON read without the dirty-tracking converter, for comparison. */
    @JsonDeserialize(converter = Converter.None.class)
    abstract static class WithoutConverter {
    }

    private static final String ACCOUNT_JSON = "{\"id\":\"b7de235a-ff5d-4252-83c2-06a605267fea\","
            + "\"account_name\":\"Acme Ltd\",\"legal_entity_type\":\"company\",\"status\":\"enabled\","
            + "\"country\":\"GB\",\"created_at\":\"2018-01-01T12:34:56+00:00\"}";

    private final ObjectMapper reader = new ObjectMapper();
    private final ObjectMapper plainReader = new ObjectMapper()
            .addMixIn(Account.class, WithoutConverter.class)
            .addMixIn(Beneficiary.class, WithoutConverter.class)
            .addMixIn(Contact.class, WithoutConverter.class)
            .addMixIn(Payer.class, WithoutConverter.class)
            .addMixIn(Payment.class, WithoutConverter.class);
    // Roughly what a Spring Boot application mapper does with dates
    private final ObjectMapper writer = new ObjectMapper().disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    public void everyTrackedModelSerializesLikeThePlainEntity() throws Exception {
        for (Class<? extends Entity> type : Arrays.asList(Beneficiary.class, Contact.class, Payer.class, Payment.class)) {
            URL json = getClass().getResource("/json/" + type.getSimpleName() + ".json");
            assertProxyMatchesPlain(type, reader.readValue(json, type), plainReader.readValue(json, type));
        }
        assertProxyMatchesPlain(Account.class, reader.readValue(ACCOUNT_JSON, Account.class),
                plainReader.readValue(ACCOUNT_JSON, Account.class));
    }

    private void assertProxyMatchesPlain(Class<?> type, Object proxy, Object plain) throws Exception {
        String name = type.getSimpleName();
        assertNotSame(name + " is proxied", type, proxy.getClass());
        assertEquals(name + " plain entity is not proxied", type, plain.getClass());

        JsonNode proxyJson = writer.readTree(writer.writeValueAsString(proxy));
        JsonNode plainJson = writer.readTree(writer.writeValueAsString(plain));
        assertEquals(name + " serializes like the plain entity", plainJson, proxyJson);
        assertFalse(name + " does not expose the tracker", proxyJson.has(ProxyTypes.MODIFICATION_TRACKER_FIELD));
        assertFalse(name + " does not expose the tracker", proxyJson.has("modification_tracker"));

        assertEquals(name + " toString describes the watched entity", plain.toString(), proxy.toString());
    }

    @Test
    public void trackerKeepsItsExistingSemanticsForRepeatedChanges() throws Exception {
        Beneficiary beneficiary = reader.readValue(getClass().getResource("/json/Beneficiary.json"), Beneficiary.class);
        String original = beneficiary.getName();

        beneficiary.setName(original); // unchanged value is not recorded
        assertTrue(tracker(beneficiary).getDirtyProperties().isEmpty());

        beneficiary.setName("First");
        beneficiary.setName("Second");
        assertEquals("Second", tracker(beneficiary).getDirtyProperties().get("name"));

        // Existing behaviour, unchanged by the proxy caching: setting a value back keeps it dirty
        beneficiary.setName(original);
        assertEquals(original, tracker(beneficiary).getDirtyProperties().get("name"));
        assertEquals(original, beneficiary.getName());
    }

    /** Public so the generated subclass (in a child class loader) can extend it. */
    public static class ConcurrencySample implements Entity {
        private String id;

        public ConcurrencySample() {
        }

        @Override
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }

    @Test
    public void concurrentFirstUseGeneratesOneProxyClass() throws Exception {
        int threads = 16;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<Class<?>>> results = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                Callable<Class<?>> task = () -> {
                    start.await();
                    return ProxyTypes.trackingProxyFor(ConcurrencySample.class);
                };
                results.add(pool.submit(task));
            }
            start.countDown();

            Set<Class<?>> generated = new HashSet<>();
            for (Future<Class<?>> result : results) {
                generated.add(result.get());
            }
            assertEquals("one proxy class for all threads", 1, generated.size());
        } finally {
            pool.shutdownNow();
        }
    }

    private static ModificationTracker tracker(Object entity) throws ReflectiveOperationException {
        return (ModificationTracker) entity.getClass().getField(ProxyTypes.MODIFICATION_TRACKER_FIELD).get(entity);
    }
}
