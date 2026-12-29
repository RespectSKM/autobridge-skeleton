package com.autobridge.notification;

import java.time.Instant;
import java.util.List;

public interface NotificationOutbox {
    /** Adds the message unless one with the same key already exists. */
    boolean enqueue(OutboxMessage message);

    List<OutboxMessage> due(Channel channel, Instant now);
}
