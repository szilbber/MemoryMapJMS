package org.example.memorymapjms.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeleteNotificationListener {

    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;

    @Value("${app.notification.to}")
    private String to;

    @Value("${app.notification.from}")
    private String from;

    @JmsListener(destination = "MemoryMapChanges",
            containerFactory = "logListenerFactory",
            subscription = "memorymap-notifications")
    public void onMessage(Message message) {
        try {
            if (!(message instanceof TextMessage textMessage)) {
                log.warn("Уведомления: пропущено сообщение типа {}", message.getClass().getSimpleName());
                return;
            }

            JsonNode root = objectMapper.readTree(textMessage.getText());
            JsonNode operation = root.get("operation");
            JsonNode entityType = root.get("entityType");
            JsonNode entityId = root.get("entityId");
            JsonNode data = root.get("data");

            if (operation == null || entityType == null || entityId == null) {
                log.warn("Уведомления: у сообщения нет обязательных полей, пропущено");
                return;
            }

            if (!"DELETE".equals(operation.asText())) {
                return;
            }

            sendMail(entityType.asText(), entityId.asLong(), data);

        } catch (Exception e) {
            log.error("Уведомления: не удалось обработать сообщение", e);
        }
    }

    private void sendMail(String entityType, long entityId, JsonNode data) throws Exception {
        String typeName = "Person".equals(entityType) ? "человек" : "место захоронения";

        String details = data == null ? "(данных нет)"
                : objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(to);
        mail.setSubject("MemoryMap: удалён объект (" + typeName + " #" + entityId + ")");
        mail.setText("В системе MemoryMap выполнено удаление.\n\n"
                + "Тип: " + entityType + "\n"
                + "Идентификатор: " + entityId + "\n\n"
                + "Данные объекта до удаления:\n" + details + "\n");

        try {
            mailSender.send(mail);
            log.info("Уведомления: письмо отправлено ({} #{})", entityType, entityId);
        } catch (MailException e) {
            log.error("Уведомления: письмо не отправлено", e);
        }
    }
}