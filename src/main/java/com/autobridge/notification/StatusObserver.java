package com.autobridge.notification;

public interface StatusObserver {
    void onStatusChanged(StatusChangedEvent event);
}
