package com.autobridge.notification;

import java.time.Clock;

/** Queues the in-app notice required for every status change (FR-16). */
public class InAppNotificationObserver implements StatusObserver {
    private final NotificationOutbox outbox;
    private final Clock clock;

    public InAppNotificationObserver(NotificationOutbox outbox, Clock clock) {
        this.outbox = outbox;
        this.clock = clock;
    }

    @Override
    public void onStatusChanged(StatusChangedEvent event) {
        String key = "status:" + event.reference() + ":" + event.newStatus() + ":IN_APP";
        outbox.enqueue(new OutboxMessage(key, Channel.IN_APP, event.ownerId(),
                "Import " + event.reference() + " is now " + event.newStatus(), clock.instant()));
    }
}
