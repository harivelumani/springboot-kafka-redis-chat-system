package com.example.Messager.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.example.Messager.model.Message;
import com.example.Messager.repository.MessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public void processMessage(Message message) {

        message.setTimestamp(LocalDateTime.now());

        // Save to PostgreSQL
        messageRepository.save(message);

        // Redis key for conversation
        String key = "chat:" + message.getSender() + ":" + message.getReceiver();

        // Push message to Redis list
        redisTemplate.opsForList().rightPush(key, message);
    }

    public List<Message> getMessages(String sender, String receiver) {

    String key = "chat:" + sender + ":" + receiver;

    // Get messages from Redis
    List<Object> cachedMessages = redisTemplate.opsForList().range(key, 0, -1);

    if (cachedMessages != null && !cachedMessages.isEmpty()) {

        return cachedMessages.stream()
                .map(msg -> (Message) msg)
                .toList();
    }

    // Cache miss → load from DB
    List<Message> messages = messageRepository.findAll();

    // Store in Redis
    for (Message message : messages) {
        redisTemplate.opsForList().rightPush(key, message);
    }

    return messages;
}
}