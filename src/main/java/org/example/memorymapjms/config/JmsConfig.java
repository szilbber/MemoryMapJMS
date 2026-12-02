package org.example.memorymapjms.config;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.Topic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jndi.JndiTemplate;

import javax.naming.NamingException;

@Configuration
public class JmsConfig {

    public static final String CONNECTION_FACTORY_JNDI = "jms/MemoryMapConnectionFactory";
    public static final String TOPIC_JNDI = "jms/MemoryMapChanges";

    @Bean
    public ConnectionFactory jmsConnectionFactory() throws NamingException {
        return new JndiTemplate().lookup(CONNECTION_FACTORY_JNDI, ConnectionFactory.class);
    }

    @Bean
    public Topic changesTopic() throws NamingException {
        return new JndiTemplate().lookup(TOPIC_JNDI, Topic.class);
    }

    @Bean
    public JmsTemplate jmsTemplate(ConnectionFactory connectionFactory) {
        JmsTemplate template = new JmsTemplate(connectionFactory);
        template.setPubSubDomain(true);
        return template;
    }


}