package com.autobridge.integration.sms;

import java.io.IOException;
import java.util.Map;

/**
 * Stands for a provider's library (the Adaptee). It is a made-up API, because no provider has been
 * chosen. It takes form fields and answers with an HTTP-style code.
 */
public interface VendorSmsClient {
    int submit(Map<String, String> fields) throws IOException;
}
