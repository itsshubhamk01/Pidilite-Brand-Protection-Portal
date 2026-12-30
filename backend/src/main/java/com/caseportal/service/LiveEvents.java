package com.caseportal.service;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.transaction.event.*;
import org.springframework.scheduling.annotation.Scheduled;
import java.util.concurrent.*;
@Service
public class LiveEvents {
 public record Changed(Long userId){}
 private final ConcurrentMap<Long,CopyOnWriteArrayList<SseEmitter>> listeners=new ConcurrentHashMap<>();
 public SseEmitter subscribe(Long id){
  SseEmitter emitter=new SseEmitter(60000L);
  var list=listeners.computeIfAbsent(id,k->new CopyOnWriteArrayList<>());
  if(list.size()>=10){emitter.complete();return emitter;}
  list.add(emitter); Runnable remove=()->{list.remove(emitter);if(list.isEmpty())listeners.remove(id,list);};
  emitter.onCompletion(remove);emitter.onTimeout(()->{remove.run();emitter.complete();});emitter.onError(e->remove.run());
  send(emitter);return emitter;
 }
 @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT,fallbackExecution=true)
 public void notify(Changed event){var list=listeners.get(event.userId());if(list!=null)list.forEach(this::send);}
 @Scheduled(fixedDelay=20000) public void heartbeat(){listeners.values().forEach(list->list.forEach(this::send));}
 private void send(SseEmitter emitter){try{emitter.send(SseEmitter.event().name("refresh").data("refresh"));}catch(Exception ex){emitter.complete();}}
}
