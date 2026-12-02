package org.example.memorymapjms.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.Topic;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.memorymapjms.entity.ChangeOperation;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChangeNotifier {

    private final JmsTemplate jmsTemplate;
    private final Topic changesTopic;
    private final ObjectMapper objectMapper;

    public record ChangeMessage(ChangeOperation operation,
                                String entityType,
                                Long entityId,
                                Object data) {
    }

    public void notifyChange(ChangeOperation operation, String entityType,
                             Long entityId, Object data) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            send(operation, entityType, entityId, data);
                        }
                    });
        } else {
            send(operation, entityType, entityId, data);
        }
    }

    private void send(ChangeOperation operation, String entityType,
                      Long entityId, Object data) {
        try {
            String body = objectMapper.writeValueAsString(
                    new ChangeMessage(operation, entityType, entityId, data));

            jmsTemplate.send(changesTopic, session -> {
                TextMessage message = session.createTextMessage(body);
                message.setStringProperty("operation", operation.name());
                message.setStringProperty("entityType", entityType);
                message.setLongProperty("entityId", entityId);
                return message;
            });
            log.info("JMS: отправлено {} {} #{}", operation, entityType, entityId);
        } catch (Exception e) {
            log.error("JMS: не удалось отправить сообщение об изменении", e);
        }
    }
}