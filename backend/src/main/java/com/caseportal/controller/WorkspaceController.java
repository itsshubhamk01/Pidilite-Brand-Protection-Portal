package com.caseportal.controller;
import com.caseportal.service.*;
import com.caseportal.entity.enums.CaseCategory;
import com.caseportal.repository.UserRepository;
import com.fasterxml.jackson.databind.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.*;
import java.util.*;
@RestController @RequestMapping("/api/workspace") @RequiredArgsConstructor @Transactional
public class WorkspaceController {
 private final JdbcTemplate jdbc; private final CurrentUserService current; private final ObjectMapper json; private final UserRepository users; private final PasswordEncoder encoder; private final SystemAuditService audit;
 @GetMapping("/preferences") public Map<String,String> preferences(){
  var result=jdbc.queryForList("select theme from portal_preference where user_id=?",String.class,current.get().getId());
  return Map.of("theme",result.isEmpty()?"light":result.getFirst());
 }
 @PutMapping("/preferences") public Map<String,String> savePreference(@RequestBody Map<String,String> body){
  String theme=body.get("theme"); if(!"light".equals(theme)&&!"dark".equals(theme))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  jdbc.update("insert into portal_preference(user_id,theme) values(?,?) on conflict(user_id) do update set theme=excluded.theme",current.get().getId(),theme);return Map.of("theme",theme);
 }
 @GetMapping("/draft") public ResponseEntity<?> draft() throws Exception{
  var rows=jdbc.queryForList("select payload,expires_at from case_draft where user_id=? and expires_at>now()",current.get().getId());
  if(rows.isEmpty())return ResponseEntity.noContent().build();
  return ResponseEntity.ok(Map.of("form",json.readTree((String)rows.getFirst().get("payload")),"expiresAt",rows.getFirst().get("expires_at")));
 }
 @PutMapping("/draft") public Map<String,Object> saveDraft(@RequestBody JsonNode body){
  if(!body.isObject()||body.toString().length()>30000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Draft too large or invalid");
  CaseQuery.assertCanReport(current.get(),CaseCategory.valueOf(body.path("category").asText()));
  var expires=LocalDateTime.now().plusHours(1);
  jdbc.update("insert into case_draft(user_id,payload,expires_at) values(?,?,?) on conflict(user_id) do update set payload=excluded.payload,expires_at=excluded.expires_at",current.get().getId(),body.toString(),expires);
  return Map.of("expiresAt",expires);
 }
 @DeleteMapping("/draft") public void deleteDraft(){jdbc.update("delete from case_draft where user_id=?",current.get().getId());}
 @Scheduled(fixedDelay=60000) public void expireDrafts(){jdbc.update("delete from case_draft where expires_at<=now()");}
 @GetMapping("/profile") public Map<String,Object> profile(){var u=current.get();return Map.of("fullName",u.getFullName(),"email",u.getEmail(),"employeeId",u.getEmployeeId(),"role",u.getRole());}
 @PostMapping("/password") public void password(@RequestBody Map<String,String> body){
  var u=current.get();String old=body.get("currentPassword"), next=body.get("newPassword");
  if(old==null||next==null||next.length()<12||next.length()>72||!encoder.matches(old,u.getPasswordHash()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Check current password; new password must be 12–72 characters");
  u.setPasswordHash(encoder.encode(next));users.save(u);audit.record(u,"PASSWORD_CHANGED","USER",String.valueOf(u.getId()),"User changed own password");
 }
}
