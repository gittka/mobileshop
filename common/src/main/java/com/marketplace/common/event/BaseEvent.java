package com.marketplace.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaseEvent<T> {
    private String eventId;
    private String eventType;
    private Instant timestamp;
    private String version;
    private String source;
    private T data;
    private EventMetadata metadata;

    public static <T> BaseEvent<T> of(String eventType, String source, T data) {
        return BaseEvent.<T>builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .timestamp(Instant.now())
                .version("1.0")
                .source(source)
                .data(data)
                .metadata(EventMetadata.builder().build())
                .build();
    }

    public static <T> BaseEvent<T> of(String eventType, String source, T data, String correlationId) {
        return BaseEvent.<T>builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .timestamp(Instant.now())
                .version("1.0")
                .source(source)
                .data(data)
                .metadata(EventMetadata.builder().correlationId(correlationId).build())
                .build();
    }
}