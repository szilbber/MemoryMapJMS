package org.example.memorymapjms.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.memorymapjms.entity.ChangeLog;
import org.example.memorymapjms.entity.ChangeOperation;
import org.example.memorymapjms.repository.ChangeLogRepository;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChangeLogListener {

    private static final Set<String> ENTITY_TYPES = Set.of("Person", "BurialLocation");

    private final ChangeLogRepository changeLogRepository;
    private final ObjectMapper objectMapper;

    @JmsListener(destination = "MemoryMapChanges",
            containerFactory = "logListenerFactory",
            subscription = "memorymap-changelog")
    public void onMessage(Message message) throws Exception {
        ChangeLog entry;
        try {
            entry = parse(message);
        } catch (IllegalArgumentException e) {
            // некорректное сообщение: фиксируем и пропускаем, повторять его бессмысленно
            log.warn("Журнал: сообщение отклонено: {}", e.getMessage());
            return;
        }
        changeLogRepository.save(entry);
        log.info("Журнал: записано {} {} #{}",
                entry.getOperation(), entry.getEntityType(), entry.getEntityId());
    }

    private ChangeLog parse(Message message) throws Exception {
        if (!(message instanceof TextMessage textMessage)) {
            throw new IllegalArgumentException("ожидался TextMessage, получен "
                    + message.getClass().getSimpleName());
        }

        JsonNode root;
        try {
            root = objectMapper.readTree(textMessage.getText());
        } catch (Exception e) {
            throw new IllegalArgumentException("тело сообщения не является корректным JSON");
        }

        JsonNode operation = root.get("operation");
        if (operation == null || !operation.isTextual()) {
            throw new IllegalArgumentException("нет поля operation");
        }
        ChangeOperation op;
        try {
            op = ChangeOperation.valueOf(operation.asText());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("неизвестная операция: " + operation.asText());
        }

        JsonNode entityType = root.get("entityType");
        if (entityType == null || !ENTITY_TYPES.contains(entityType.asText())) {
            throw new IllegalArgumentException("неизвестный тип сущности: " + entityType);
        }

        JsonNode entityId = root.get("entityId");
        if (entityId == null || !entityId.isIntegralNumber()) {
            throw new IllegalArgumentException("entityId отсутствует или не является числом");
        }

        JsonNode data = root.get("data");
        if (data == null || data.isNull()) {
            throw new IllegalArgumentException("нет поля data");
        }

        ChangeLog entry = new ChangeLog();
        entry.setOperation(op);
        entry.setEntityType(entityType.asText());
        entry.setEntityId(entityId.asLong());
        entry.setDetails(data.toString());
        return entry;
    }
}