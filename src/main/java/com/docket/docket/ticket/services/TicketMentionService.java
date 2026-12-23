package com.docket.docket.ticket.services;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.docket.docket.ticket.dtos.MentionTokens;
import com.docket.docket.ticket.dtos.TicketMentionDto;
import com.docket.docket.ticket.exceptions.MentionedTicketNotFoundException;
import com.docket.docket.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketMentionService {

    private final TicketRepository tickets;

    public void requireInProject(UUID projectId, String text, String oldText) {
        Set<UUID> added = MentionTokens.parseTickets(text);
        added.removeAll(MentionTokens.parseTickets(oldText));
        if (added.isEmpty()) return;

        if (tickets.countByProjectIdAndIdIn(projectId, added) != added.size()) {
            throw new MentionedTicketNotFoundException();
        }
    }

    public List<TicketMentionDto> mentionsIn(UUID projectId, String text) {
        return mentionsByText(projectId, List.of(text)).get(text);
    }

    public Map<String, List<TicketMentionDto>> mentionsByText(UUID projectId, Collection<String> texts) {
        Map<String, Set<UUID>> idsByText = texts.stream()
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toMap(Function.identity(), MentionTokens::parseTickets));
        Map<UUID, TicketMentionDto> found = findByIds(projectId, idsByText.values().stream()
            .flatMap(Set::stream)
            .collect(Collectors.toSet()));
        return idsByText.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().stream()
                .map(found::get)
                .filter(Objects::nonNull)
                .toList()));
    }

    private Map<UUID, TicketMentionDto> findByIds(UUID projectId, Set<UUID> ids) {
        if (ids.isEmpty()) return Map.of();

        return tickets.findMentionsByIds(projectId, ids).stream()
            .collect(Collectors.toMap(TicketMentionDto::id, Function.identity()));
    }
}
