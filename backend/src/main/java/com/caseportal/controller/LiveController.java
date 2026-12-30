package com.caseportal.controller;
import com.caseportal.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
@RestController @RequiredArgsConstructor
public class LiveController {
 private final LiveEvents live; private final CurrentUserService current;
 @GetMapping(value="/api/live",produces="text/event-stream") public SseEmitter events(){return live.subscribe(current.get().getId());}
}
