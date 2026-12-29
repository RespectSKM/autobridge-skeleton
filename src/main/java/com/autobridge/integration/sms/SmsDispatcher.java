package com.autobridge.integration.sms;

import com.autobridge.notification.Channel;
import com.autobridge.notification.NotificationOutbox;
import com.autobridge.notification.OutboxMessage;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

/** Sends due SMS reminders through whatever SmsSender it is given. */
public class SmsDispatcher {
    private final NotificationOutbox outbox;
    private final SmsSender sender;
    private final Clock clock;

    public SmsDispatcher(NotificationOutbox outbox, SmsSender sender, Clock clock) {
        this.outbox = outbox;
        this.sender = sender;
        this.clock = clock;
    }

    /** Returns the number of messages that were attempted. */
    public int dispatchDue() {
        Instant now = clock.instant();
        List<OutboxMessage> due = outbox.due(Channel.SMS, now);
        for (OutboxMessage message : due) {
            switch (sender.send(message.getRecipient(), message.getText())) {
                case ACCEPTED -> message.markSent();
                case RETRY_LATER -> message.markRetry(now);
                case REJECTED -> message.markRejected();
            }
        }
        return due.size();
    }
}
