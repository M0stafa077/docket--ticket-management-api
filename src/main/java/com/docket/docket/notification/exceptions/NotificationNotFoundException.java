package com.docket.docket.notification.exceptions;

import com.docket.docket.common.exceptions.NotFoundException;

public class NotificationNotFoundException extends NotFoundException {

    public NotificationNotFoundException() {
        super("notification_not_found", "Notification not found");
    }
}
