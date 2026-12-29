package com.autobridge.integration.sms;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class VendorSmsAdapterTest {

    private static SmsResult sendWithCode(int code) {
        return new VendorSmsAdapter(fields -> code, "AutoBridge").send("0241234567", "Reminder");
    }

    @Test
    void convertsALocalNumberToTheProviderFormat() {
        Map<String, String> seen = new HashMap<>();
        VendorSmsClient client = fields -> {
            seen.putAll(fields);
            return 202;
        };

        SmsResult result = new VendorSmsAdapter(client, "AutoBridge").send("024 123 4567", "Reminder");

        assertEquals(SmsResult.ACCEPTED, result);
        assertEquals("233241234567", seen.get("to"));
        assertEquals("AutoBridge", seen.get("from"));
    }

    @Test
    void mapsProviderCodesToResults() {
        assertEquals(SmsResult.RETRY_LATER, sendWithCode(429));
        assertEquals(SmsResult.RETRY_LATER, sendWithCode(503));
        assertEquals(SmsResult.REJECTED, sendWithCode(400));
    }

    @Test
    void treatsANetworkErrorAsRetryable() {
        VendorSmsClient offline = fields -> { throw new IOException("no network"); };

        assertEquals(SmsResult.RETRY_LATER,
                new VendorSmsAdapter(offline, "AutoBridge").send("+233241234567", "Reminder"));
    }

    @Test
    void rejectsABadNumberWithoutCallingTheProvider() {
        VendorSmsClient mustNotBeCalled = fields -> { throw new AssertionError("called"); };

        assertEquals(SmsResult.REJECTED,
                new VendorSmsAdapter(mustNotBeCalled, "AutoBridge").send("12345", "Reminder"));
    }
}
