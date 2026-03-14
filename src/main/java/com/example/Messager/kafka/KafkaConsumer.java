package com.example.Messager.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.example.Messager.model.Message;
import com.example.Messager.service.MessageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KafkaConsumer {

    private final MessageService messageService;

    @KafkaListener(topics = "chat-topic", groupId = "chat-group")
    public void consume(Message message) {

        messageService.processMessage(message);
        System.out.println("Message saved to DB: " + message.getContent());

    }
}