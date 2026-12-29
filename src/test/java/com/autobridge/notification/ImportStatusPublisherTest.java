package com.autobridge.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.autobridge.domain.ShipmentStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ImportStatusPublisherTest {
    private final Instant now = Instant.parse("2026-12-25T08:00:00Z");
    private final Clock clock = Clock.fixed(now, ZoneOffset.UTC);
    private final NotificationOutbox outbox = new InMemoryNotificationOutbox();
    private final ImportStatusPublisher publisher = new ImportStatusPublisher();
    private final StatusObserver inApp = new InAppNotificationObserver(outbox, clock);

    @BeforeEach
    void subscribe() {
        publisher.subscribe(inApp);
        publisher.subscribe(new EmailNotificationObserver(outbox, clock));
    }

    private StatusChangedEvent event(boolean emailAlerts) {
        return new StatusChangedEvent("AB-1", ShipmentStatus.SHIPPED, "user-1", "a@example.com", emailAlerts);
    }

    @Test
    void queuesInAppAndEmailWhenEmailIsEnabled() {
        publisher.publish(event(true));

        assertEquals(1, outbox.due(Channel.IN_APP, now).size());
        assertEquals(1, outbox.due(Channel.EMAIL, now).size());
    }

    @Test
    void queuesNoEmailWhenEmailIsDisabled() {
        publisher.publish(event(false));

        assertEquals(1, outbox.due(Channel.IN_APP, now).size());
        assertEquals(0, outbox.due(Channel.EMAIL, now).size());
    }

    @Test
    void doesNotQueueTheSameStatusTwice() {
        publisher.publish(event(true));
        publisher.publish(event(true));

        assertEquals(1, outbox.due(Channel.IN_APP, now).size());
    }

    @Test
    void oneFailingObserverDoesNotStopTheOthers() {
        ImportStatusPublisher other = new ImportStatusPublisher();
        other.subscribe(e -> { throw new IllegalStateException("broken"); });
        other.subscribe(inApp);

        int failures = other.publish(event(false));

        assertEquals(1, failures);
        assertEquals(1, outbox.due(Channel.IN_APP, now).size());
    }

    @Test
    void anUnsubscribedObserverIsNotCalled() {
        publisher.unsubscribe(inApp);

        publisher.publish(event(false));

        assertEquals(0, outbox.due(Channel.IN_APP, now).size());
    }
}
