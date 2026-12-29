package com.autobridge.notification;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/** The subject in the Observer pattern. It knows observers only through their interface. */
public class ImportStatusPublisher {
    private static final Logger LOG = Logger.getLogger(ImportStatusPublisher.class.getName());
    private final List<StatusObserver> observers = new CopyOnWriteArrayList<>();

    public void subscribe(StatusObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(StatusObserver observer) {
        observers.remove(observer);
    }

    /** Tells every observer. A failure in one does not stop the others. */
    public int publish(StatusChangedEvent event) {
        int failures = 0;
        for (StatusObserver observer : observers) {
            try {
                observer.onStatusChanged(event);
            } catch (RuntimeException ex) {
                failures++;
                LOG.log(Level.WARNING, "Observer failed for record " + event.reference(), ex);
            }
        }
        return failures;
    }
}
