package com.currencycloud.client.dirty;

import net.bytebuddy.ByteBuddy;
import net.bytebuddy.TypeCache;
import net.bytebuddy.description.modifier.FieldPersistence;
import net.bytebuddy.description.modifier.Visibility;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.matcher.ElementMatchers;

/**
 * Generates and caches the proxy subclasses used for dirty tracking.
 * <p>
 * One proxy class is generated per entity type and reused for every instance. The per-instance
 * interceptor is stored in a public field of the proxy instead of being baked into the class, so
 * creating a proxy no longer defines a new class (and class loader) for every deserialized entity.
 * <p>
 * The caches are segmented by the entity's class loader and keyed by class <em>name</em>: a
 * {@code Class} key would strongly reference its class loader and stop it from being unloaded
 * (see {@link TypeCache}). {@link TypeCache.WithInlineExpunction} drops entries of collected class
 * loaders on use. {@link TypeCache.Sort#STRONG} keeps each proxy class for the life of its class
 * loader: there is about one per entity type, so a class is generated once and never regenerated, and
 * any serializer a long-lived ObjectMapper caches for it stays valid. Soft references would save no
 * meaningful memory and would make class identity depend on heap pressure.
 * <p>
 * <b>Constructor assumption:</b> the delegate field is assigned after the proxy is constructed, and
 * {@link MethodDelegation#toField(String)} throws a {@code NullPointerException} if a delegated method
 * runs before that. This is safe because the SDK models' no-argument constructors do not call
 * overridable methods. Keep it that way for any model that uses dirty tracking.
 */
public final class ProxyTypes {

    public static final String MODIFICATION_TRACKER_FIELD = "modificationTracker";
    public static final String MODIFIED_VALUE_PROVIDER_FIELD = "modifiedValueProvider";

    private static final TypeCache<String> TRACKING_PROXIES = new TypeCache.WithInlineExpunction<>(TypeCache.Sort.STRONG);
    private static final TypeCache<String> MODIFIED_VALUE_PROXIES = new TypeCache.WithInlineExpunction<>(TypeCache.Sort.STRONG);

    private ProxyTypes() {
    }

    /** Proxy type whose methods delegate to the {@link ModificationTracker} in {@value #MODIFICATION_TRACKER_FIELD}. */
    public static Class<?> trackingProxyFor(Class<?> type) {
        return proxyFor(TRACKING_PROXIES, type, MODIFICATION_TRACKER_FIELD, ModificationTracker.class);
    }

    /** Proxy type whose methods delegate to the {@link ModifiedValueProvider} in {@value #MODIFIED_VALUE_PROVIDER_FIELD}. */
    public static Class<?> modifiedValueProxyFor(Class<?> type) {
        return proxyFor(MODIFIED_VALUE_PROXIES, type, MODIFIED_VALUE_PROVIDER_FIELD, ModifiedValueProvider.class);
    }

    private static Class<?> proxyFor(TypeCache<String> cache, Class<?> type, String fieldName, Class<?> fieldType) {
        ClassLoader classLoader = type.getClassLoader();
        // The monitor makes concurrent first use generate the class only once.
        return cache.findOrInsert(classLoader, type.getName(), () -> new ByteBuddy()
                .subclass(type)
                // transient: Jackson skips transient fields, so the delegate never appears in JSON
                .defineField(fieldName, fieldType, Visibility.PUBLIC, FieldPersistence.TRANSIENT)
                // equals/hashCode keep Object's identity semantics on the proxy. Delegating them to the
                // watched instance made proxy.equals(proxy) false.
                .method(ElementMatchers.not(ElementMatchers.isEquals().or(ElementMatchers.isHashCode())))
                .intercept(MethodDelegation.toField(fieldName))
                .make()
                .load(classLoader)
                .getLoaded(), cache);
    }
}
