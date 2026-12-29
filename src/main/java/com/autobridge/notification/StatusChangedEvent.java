package com.autobridge.notification;

import com.autobridge.domain.ShipmentStatus;

/** What observers are told when an import record changes status. */
public record StatusChangedEvent(String reference, ShipmentStatus newStatus, String ownerId,
                                 String email, boolean emailAlerts) {
}
