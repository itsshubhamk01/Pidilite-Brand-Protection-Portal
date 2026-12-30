package com.caseportal.service;
import com.caseportal.entity.*;
import com.caseportal.entity.enums.*;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;
import java.time.*;
import java.util.*;
public final class CaseQuery {
 private CaseQuery(){}
 public static final Set<CaseStatus> TERMINAL=EnumSet.of(CaseStatus.CLOSED,CaseStatus.REJECTED,CaseStatus.WITHDRAWN,CaseStatus.CANCELLED);
 public static final Set<CaseStatus> RND=EnumSet.of(CaseStatus.RND_ASSIGNED,CaseStatus.RND_IN_REVIEW);
 public static final Set<CaseStatus> PENDING=EnumSet.of(CaseStatus.PENDING_REQUESTER,CaseStatus.PENDING_REQUESTER_REPRESENTATION,CaseStatus.INTAKE_CLARIFICATION,CaseStatus.PENDING_APPROVAL,CaseStatus.TRANSFER_PENDING,CaseStatus.ON_HOLD,CaseStatus.RND_ASSIGNED,CaseStatus.RND_IN_REVIEW,CaseStatus.REOPEN_REQUEST,CaseStatus.APPEAL);
 public static Specification<CaseRecord> scoped(User user, CaseCategory category, CaseStatus status,String q,String group,String month){
  return (root,query,cb)->{
   List<Predicate> p=new ArrayList<>();
   p.add(cb.equal(root.get("archived"),"archived".equals(group)));
   switch(user.getRole()){
    case VIEWER -> p.add(cb.equal(root.get("requester").get("id"),user.getId()));
    case RND -> p.add(cb.equal(root.get("currentOwner").get("id"),user.getId()));
    case COPYCAT_ADMIN -> p.add(cb.equal(root.get("category"),CaseCategory.COPYCAT));
    case COUNTERFEIT_ADMIN -> p.add(cb.equal(root.get("category"),CaseCategory.COUNTERFEIT));
    default -> {}
   }
   if(category!=null)p.add(cb.equal(root.get("category"),category));
   if(status!=null)p.add(cb.equal(root.get("status"),status));
   if("open".equals(group))p.add(cb.not(root.get("status").in(TERMINAL)));
   if("rnd".equals(group))p.add(root.get("status").in(RND));
   if("pending".equals(group))p.add(root.get("status").in(PENDING));
   if(month!=null&&!month.isBlank()){
    LocalDateTime start=YearMonth.parse(month).atDay(1).atStartOfDay();
    p.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("createdDate"),start));
    p.add(cb.lessThan(root.<LocalDateTime>get("createdDate"),start.plusMonths(1)));
   }
   if(q!=null&&!q.isBlank()){
    String term="%"+q.trim().toLowerCase(Locale.ROOT).replace("!","!!").replace("%","!%").replace("_","!_")+"%";
    List<Predicate> matches=new ArrayList<>();
    for(String field:List.of("caseCode","title","description","product","brand","location"))matches.add(cb.like(cb.lower(root.<String>get(field)),term,'!'));
    matches.add(cb.like(cb.lower(root.join("requester",JoinType.LEFT).<String>get("fullName")),term,'!'));
    matches.add(cb.like(cb.lower(root.join("currentOwner",JoinType.LEFT).<String>get("fullName")),term,'!'));
    p.add(cb.or(matches.toArray(Predicate[]::new)));
   }
   return cb.and(p.toArray(Predicate[]::new));
  };
 }
 public static void assertCanReport(User u, CaseCategory c){
  if(!u.isActive()||u.getRole()==Role.RND||(u.getRole()==Role.COPYCAT_ADMIN&&c!=CaseCategory.COPYCAT)||(u.getRole()==Role.COUNTERFEIT_ADMIN&&c!=CaseCategory.COUNTERFEIT))
   throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Case type is not authorized for this account");
 }
}
