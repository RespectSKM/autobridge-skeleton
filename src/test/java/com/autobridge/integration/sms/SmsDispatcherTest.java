package com.autobridge.integration.sms;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.autobridge.notification.Channel;
import com.autobridge.notification.InMemoryNotificationOutbox;
import com.autobridge.notification.NotificationOutbox;
import com.autobridge.notification.OutboxMessage;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class SmsDispatcherTest {
    private final Instant start = Instant.parse("2026-12-25T08:00:00Z");
    private final NotificationOutbox outbox = new InMemoryNotificationOutbox();

    private OutboxMessage queue() {
        OutboxMessage message = new OutboxMessage("deadline:1:14", Channel.SMS, "0241234567", "Due soon", start);
        outbox.enqueue(message);
        return message;
    }

    private int runAt(Instant time, SmsResult result) {
        return new SmsDispatcher(outbox, (phone, text) -> result, Clock.fixed(time, ZoneOffset.UTC)).dispatchDue();
    }

    @Test
    void marksAnAcceptedMessageAsSentAndDoesNotResendIt() {
        OutboxMessage message = queue();

        runAt(start, SmsResult.ACCEPTED);

        assertEquals(OutboxMessage.Status.SENT, message.getStatus());
        assertEquals(0, runAt(start.plus(Duration.ofHours(1)), SmsResult.ACCEPTED));
    }

    @Test
    void waitsFifteenMinutesBeforeRetrying() {
        queue();
        runAt(start, SmsResult.RETRY_LATER);

        assertEquals(0, runAt(start.plus(Duration.ofMinutes(14)), SmsResult.ACCEPTED));
        assertEquals(1, runAt(start.plus(Duration.ofMinutes(15)), SmsResult.ACCEPTED));
    }

    @Test
    void givesUpAfterThreeRetries() {
        OutboxMessage message = queue();

        for (int i = 0; i <= 3; i++) {
            runAt(start.plus(Duration.ofMinutes(15L * i)), SmsResult.RETRY_LATER);
        }

        assertEquals(OutboxMessage.Status.FAILED, message.getStatus());
        assertEquals(4, message.getAttempts());
    }

    @Test
    void doesNotRetryARejectedMessage() {
        OutboxMessage message = queue();

        runAt(start, SmsResult.REJECTED);

        assertEquals(OutboxMessage.Status.FAILED, message.getStatus());
    }
}
