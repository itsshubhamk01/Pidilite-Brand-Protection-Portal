package com.caseportal.controller;

import com.caseportal.entity.User;
import com.caseportal.service.ChatbotService;
import com.caseportal.service.CurrentUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@org.springframework.transaction.annotation.Transactional
@RestController
@RequestMapping("/api/chatbot")
@RequiredArgsConstructor
public class ChatbotController {
    private final ChatbotService chatbotService;
    private final CurrentUserService currentUserService;

    public record Query(@NotBlank String question) {}
    public record Answer(String answer) {}

    @PostMapping("/query")
    public Answer query(@Valid @RequestBody Query query) {
        User user = currentUserService.get();
        return new Answer(chatbotService.answer(user, query.question()));
    }
}
