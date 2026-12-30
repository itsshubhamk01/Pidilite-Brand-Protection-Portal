package com.caseportal.service;
import com.caseportal.entity.*;
import com.caseportal.entity.enums.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
class CaseAccessTest {
 private final CaseAccessService access=new CaseAccessService();
 @Test void categoryAdminCannotReportOtherCategory(){
  User copycat=User.builder().id(1L).role(Role.COPYCAT_ADMIN).active(true).build();
  assertDoesNotThrow(()->CaseQuery.assertCanReport(copycat,CaseCategory.COPYCAT));
  assertThrows(ResponseStatusException.class,()->CaseQuery.assertCanReport(copycat,CaseCategory.COUNTERFEIT));
 }
 @Test void categoryAndOwnerBoundaries(){
  User requester=User.builder().id(2L).role(Role.VIEWER).build();
  User other=User.builder().id(3L).role(Role.VIEWER).build();
  CaseRecord c=CaseRecord.builder().category(CaseCategory.COUNTERFEIT).currentQueue("COUNTERFEIT_ADMIN").requester(requester).build();
  assertTrue(access.canView(requester,c));assertFalse(access.canView(other,c));
  assertFalse(access.canView(User.builder().role(Role.COPYCAT_ADMIN).build(),c));
  assertTrue(access.canView(User.builder().role(Role.SUPER_ADMIN).build(),c));
 }
}
