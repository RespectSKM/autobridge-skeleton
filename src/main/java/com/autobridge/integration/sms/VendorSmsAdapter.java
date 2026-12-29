package com.autobridge.integration.sms;

import java.io.IOException;
import java.util.Map;
import java.util.regex.Pattern;

/** Translates between SmsSender and the provider's interface. */
public class VendorSmsAdapter implements SmsSender {
    private static final Pattern GHANA_LOCAL = Pattern.compile("0\\d{9}");
    private static final Pattern GHANA_INTERNATIONAL = Pattern.compile("\\+233\\d{9}");

    private final VendorSmsClient client;
    private final String senderId;

    public VendorSmsAdapter(VendorSmsClient client, String senderId) {
        this.client = client;
        this.senderId = senderId;
    }

    @Override
    public SmsResult send(String phoneNumber, String text) {
        String number = toProviderFormat(phoneNumber);
        if (number == null) {
            return SmsResult.REJECTED;
        }
        try {
            int code = client.submit(Map.of("to", number, "from", senderId, "message", text));
            if (code >= 200 && code < 300) {
                return SmsResult.ACCEPTED;
            }
            return code == 429 || code >= 500 ? SmsResult.RETRY_LATER : SmsResult.REJECTED;
        } catch (IOException ex) {
            return SmsResult.RETRY_LATER;
        }
    }

    private static String toProviderFormat(String phone) {
        String compact = phone == null ? "" : phone.replace(" ", "");
        if (GHANA_LOCAL.matcher(compact).matches()) {
            return "233" + compact.substring(1);
        }
        return GHANA_INTERNATIONAL.matcher(compact).matches() ? compact.substring(1) : null;
    }
}
