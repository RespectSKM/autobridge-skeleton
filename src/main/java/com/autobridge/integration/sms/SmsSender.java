package com.autobridge.integration.sms;

/** AutoBridge's own view of sending a text message (the Target in the Adapter pattern). */
public interface SmsSender {
    SmsResult send(String phoneNumber, String text);
}
