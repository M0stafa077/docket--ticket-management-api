package com.docket.docket.ticket.audit;

import java.util.Arrays;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import com.docket.docket.ticket.entities.Ticket;
import com.docket.docket.ticket.entities.TicketChange;
import com.docket.docket.ticket.enums.TicketChangeReason;
import com.docket.docket.ticket.enums.TicketField;
import com.docket.docket.ticket.repositories.TicketChangeRepository;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@Aspect
@Component
@RequiredArgsConstructor
public class TicketAuditAspect {

    private final TicketChangeRepository changes;

    @Around("@annotation(audit)")
    public Object recordChange(ProceedingJoinPoint joinPoint, TicketAudit audit) throws Throwable {
        Object[] args = joinPoint.getArgs();
        Ticket ticket = (Ticket) args[0];
        User actor = (User) args[args.length - 1];
        TicketField field = audit.field();
        TicketChangeReason reason = Arrays.stream(audit.reason()).findFirst().orElse(null);

        Object oldValue = valueOf(ticket, field);
        Object result = joinPoint.proceed();
        Object newValue = valueOf(ticket, field);

        TicketChange.between(ticket, field, oldValue, newValue, reason, actor).ifPresent(changes::save);
        return result;
    }

    private static Object valueOf(Ticket ticket, TicketField field) {
        return switch (field) {
            case STATUS -> ticket.getStatus();
            case PRIORITY -> ticket.getPriority();
            case DUE_DATE -> ticket.getDueDate();
            case ASSIGNEE -> ticket.getAssignee();
        };
    }
}
