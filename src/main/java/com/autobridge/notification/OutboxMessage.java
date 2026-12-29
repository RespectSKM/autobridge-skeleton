package com.autobridge.notification;

import java.time.Duration;
import java.time.Instant;

/** A message waiting to be sent, with its retry state (FR-44). */
public class OutboxMessage {
    public enum Status { PENDING, SENT, FAILED }

    public static final int MAX_RETRIES = 3;
    public static final Duration RETRY_DELAY = Duration.ofMinutes(15);

    private final String dedupeKey;
    private final Channel channel;
    private final String recipient;
    private final String text;
    private Status status = Status.PENDING;
    private int attempts;
    private Instant nextAttemptAt;

    public OutboxMessage(String dedupeKey, Channel channel, String recipient, String text, Instant due) {
        this.dedupeKey = dedupeKey;
        this.channel = channel;
        this.recipient = recipient;
        this.text = text;
        this.nextAttemptAt = due;
    }

    public void markSent() {
        attempts++;
        status = Status.SENT;
    }

    /** Schedules a retry, or gives up after the first try and three retries. */
    public void markRetry(Instant now) {
        attempts++;
        if (attempts > MAX_RETRIES) {
            status = Status.FAILED;
        } else {
            nextAttemptAt = now.plus(RETRY_DELAY);
        }
    }

    public void markRejected() {
        attempts++;
        status = Status.FAILED;
    }

    public boolean isDue(Instant now) {
        return status == Status.PENDING && !nextAttemptAt.isAfter(now);
    }

    public String getDedupeKey() { return dedupeKey; }
    public Channel getChannel() { return channel; }
    public String getRecipient() { return recipient; }
    public String getText() { return text; }
    public Status getStatus() { return status; }
    public int getAttempts() { return attempts; }
}
