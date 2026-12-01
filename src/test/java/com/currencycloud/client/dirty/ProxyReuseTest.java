package com.currencycloud.client.dirty;

import com.currencycloud.client.model.Beneficiary;
import org.junit.Test;

import java.lang.management.ManagementFactory;
import java.util.HashSet;
import java.util.Set;

import static com.currencycloud.client.DeserialisationTest.readJson;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class ProxyReuseTest {

    @Test
    public void deserializedEntitiesShareOneProxyClassButKeepTheirOwnTracker() throws Exception {
        Beneficiary first = readJson(Beneficiary.class);
        Beneficiary second = readJson(Beneficiary.class);

        assertNotSame(Beneficiary.class, first.getClass());
        assertSame("one proxy class per entity type", first.getClass(), second.getClass());

        first.setEmail("first@example.com");

        assertEquals("first@example.com", first.getEmail());
        assertNull(second.getEmail());
        assertEquals("first@example.com", tracker(first).getDirtyProperties().get("email"));
        assertTrue("trackers are not shared", tracker(second).getDirtyProperties().isEmpty());
    }

    @Test
    public void repeatedDeserializationDoesNotLoadNewClasses() throws Exception {
        readJson(Beneficiary.class); // warm up: generates the proxy class once

        long loadedBefore = ManagementFactory.getClassLoadingMXBean().getTotalLoadedClassCount();
        for (int i = 0; i < 1_000; i++) {
            readJson(Beneficiary.class);
        }
        long loadedAfter = ManagementFactory.getClassLoadingMXBean().getTotalLoadedClassCount();

        assertTrue("expected no new classes per deserialization, but " + (loadedAfter - loadedBefore) + " were loaded",
                loadedAfter - loadedBefore < 50);
    }

    @Test
    public void proxiesUseIdentityEquality() throws Exception {
        Beneficiary first = readJson(Beneficiary.class);
        Beneficiary second = readJson(Beneficiary.class);

        assertTrue("a proxy equals itself", first.equals(first));
        assertFalse("separate proxies are not equal", first.equals(second));
        assertEquals("hashCode is stable", first.hashCode(), first.hashCode());

        Set<Beneficiary> set = new HashSet<>();
        set.add(first);
        assertTrue(set.contains(first));
        assertTrue(set.remove(first));
    }

    @Test
    public void toStringStillDescribesTheWatchedEntity() throws Exception {
        Beneficiary beneficiary = readJson(Beneficiary.class);

        String text = beneficiary.toString();

        assertTrue(text, text.contains("\"id\":\"" + beneficiary.getId() + "\""));
        assertTrue(text, text.contains("\"name\":\"" + beneficiary.getName() + "\""));
        assertFalse("dates are written as text, not timestamps: " + text, text.matches(".*\"createdAt\":\\d+.*"));
    }

    private static ModificationTracker tracker(Object entity) throws ReflectiveOperationException {
        return (ModificationTracker) entity.getClass().getField(ProxyTypes.MODIFICATION_TRACKER_FIELD).get(entity);
    }
}
