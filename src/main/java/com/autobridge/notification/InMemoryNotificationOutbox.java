package com.autobridge.notification;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** For tests and the prototype only: messages are lost when the program stops. */
public class InMemoryNotificationOutbox implements NotificationOutbox {
    private final Map<String, OutboxMessage> messages = new LinkedHashMap<>();

    @Override
    public synchronized boolean enqueue(OutboxMessage message) {
        return messages.putIfAbsent(message.getDedupeKey(), message) == null;
    }

    @Override
    public synchronized List<OutboxMessage> due(Channel channel, Instant now) {
        return messages.values().stream()
                .filter(m -> m.getChannel() == channel && m.isDue(now))
                .toList();
    }
}
