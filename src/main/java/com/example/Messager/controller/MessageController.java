package com.example.Messager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.example.Messager.kafka.KafkaProducer;
import com.example.Messager.model.Message;
import com.example.Messager.service.MessageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class MessageController {

    private final KafkaProducer kafkaProducer;
    private final MessageService messageService;

    @PostMapping("/send")
    public String sendMessage(@RequestBody Message message) {

        kafkaProducer.sendMessage(message);

        return "Message sent successfully";
    }

    @GetMapping("/messages/{sender}/{receiver}")
public List<Message> getMessages(
        @PathVariable String sender,
        @PathVariable String receiver) {

    return messageService.getMessages(sender, receiver);
}
}