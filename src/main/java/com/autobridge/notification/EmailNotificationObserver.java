package com.autobridge.notification;

import java.time.Clock;

/** Queues an email only when the owner has switched email alerts on (FR-37). */
public class EmailNotificationObserver implements StatusObserver {
    private final NotificationOutbox outbox;
    private final Clock clock;

    public EmailNotificationObserver(NotificationOutbox outbox, Clock clock) {
        this.outbox = outbox;
        this.clock = clock;
    }

    @Override
    public void onStatusChanged(StatusChangedEvent event) {
        if (!event.emailAlerts() || event.email() == null || event.email().isBlank()) {
            return;
        }
        String key = "status:" + event.reference() + ":" + event.newStatus() + ":EMAIL";
        outbox.enqueue(new OutboxMessage(key, Channel.EMAIL, event.email(),
                "Import " + event.reference() + " is now " + event.newStatus(), clock.instant()));
    }
}
