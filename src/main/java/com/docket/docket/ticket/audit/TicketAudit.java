package com.docket.docket.ticket.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.docket.docket.ticket.enums.TicketChangeReason;
import com.docket.docket.ticket.enums.TicketField;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface TicketAudit {

    TicketField field();

    TicketChangeReason[] reason() default {};
}
