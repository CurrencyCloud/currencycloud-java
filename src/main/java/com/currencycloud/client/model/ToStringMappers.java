package com.currencycloud.client.model;

import com.currencycloud.client.Utils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.text.SimpleDateFormat;

/**
 * Shared, preconfigured mappers for the models' {@code toString()} methods.
 * <p>
 * {@code ObjectMapper} is thread-safe once configured and copies its {@code DateFormat} per use,
 * so one instance can serve every call instead of building a new mapper for each {@code toString()}.
 */
final class ToStringMappers {

    /** Dates written as text in {@link Utils#dateFormat}. */
    static final ObjectMapper WITH_DATES = new ObjectMapper()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .setDateFormat(new SimpleDateFormat(Utils.dateFormat));

    /** Jackson defaults. */
    static final ObjectMapper DEFAULT = new ObjectMapper();

    private ToStringMappers() {
    }
}
