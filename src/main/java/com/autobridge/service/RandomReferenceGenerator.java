package com.autobridge.service;

import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class RandomReferenceGenerator implements ReferenceGenerator {
    @Override
    public String next() {
        return "AB-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
    }
}
