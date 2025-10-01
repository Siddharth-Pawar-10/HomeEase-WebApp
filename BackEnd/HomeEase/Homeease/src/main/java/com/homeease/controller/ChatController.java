package com.homeease.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.homeease.entity.Chat;
import com.homeease.repository.ChatRepository;

@RestController
@CrossOrigin
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatRepository chatRepository;

    // -------------------- SAVE CHAT --------------------
    @PostMapping
    public void saveChat(@RequestBody Chat chat) {
        chatRepository.save(chat);
    }

    // -------------------- GET CHAT (Sender → Receiver) --------------------
    @GetMapping("/from/{senderId}/to/{receiverId}")
    public List<Chat> getSenderChat(@PathVariable int senderId, @PathVariable int receiverId) {
        List<Chat> list = chatRepository.findBySenderId(senderId);
        return list.stream()
                   .filter(chat -> chat.getReceiverId() == receiverId)
                   .collect(Collectors.toList());
    }

    // -------------------- GET CHAT (Receiver ← Sender) --------------------
    @GetMapping("/to/{receiverId}/from/{senderId}")
    public List<Chat> getOwnerChat(@PathVariable int senderId, @PathVariable int receiverId) {
        List<Chat> list = chatRepository.findByReceiverId(receiverId);
        return list.stream()
                   .filter(chat -> chat.getSenderId() == senderId)
                   .collect(Collectors.toList());
    }

    // -------------------- GET ALL CHATS FOR RECEIVER --------------------
    @GetMapping("/to/{receiverId}")
    public List<Chat> getChatsForReceiver(@PathVariable int receiverId) {
        return chatRepository.findByReceiverId(receiverId);
    }
}