package com.caseportal.service;
import com.caseportal.entity.User;
import com.caseportal.entity.enums.*;
import com.caseportal.repository.CaseRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
@Service @RequiredArgsConstructor
public class ChatbotService {
 private final CaseRecordRepository cases;
 @Transactional(readOnly=true)
 public String answer(User user,String question){
  String q=question.toLowerCase(Locale.ROOT);
  CaseCategory category=q.contains("counterfeit")?CaseCategory.COUNTERFEIT:q.contains("copycat")?CaseCategory.COPYCAT:null;
  String group=q.contains("r&d")||q.contains("rnd")?"rnd":q.contains("pending")?"pending":q.contains("open")?"open":null;
  CaseStatus status=q.contains("closed")?CaseStatus.CLOSED:q.contains("rejected")?CaseStatus.REJECTED:null;
  if(q.contains("workflow")||q.contains("how to report"))return "Guide (predefined): Report a case, attach evidence, then the category administrator receives, triages and assigns it. Authorized R&D reviewers return findings for final action and closure.";
  if(group!=null||status!=null||category!=null||q.contains("case")&&q.contains("total")){
   long count=cases.count(CaseQuery.scoped(user,category,status,null,group,null));
   return "Live authorized data: "+count+" "+(group==null?"":group+" ")+(status==null?"":status.name().toLowerCase(Locale.ROOT)+" ")+(category==null?"":category.name().toLowerCase(Locale.ROOT)+" ")+"cases.";
  }
  return "Guide (predefined): Ask for total, open, closed, rejected, copycat, counterfeit or R&D pending cases. You can also ask how to report a case or about the workflow.";
 }
}
