package com.caseportal.config;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import javax.sql.DataSource;
@Configuration
public class PortalStartup {
 @Bean ApplicationRunner setupPortal(DataSource ds,JdbcTemplate jdbc,PasswordEncoder encoder,
 @Value("${app.demo.enabled:true}") boolean demo,@Value("${app.production:false}") boolean prod,
 @Value("${app.recruiter-access:false}") boolean recruiter,
 @Value("${app.security.jwt.secret}") String secret,
 @Value("${app.integration.api-key}") String key,
 @Value("${BOOTSTRAP_ADMIN_EMAIL:}") String email,@Value("${BOOTSTRAP_ADMIN_PASSWORD:}") String password){
 return args->{
  if(recruiter && (prod || !demo || !"bpp_recruiter_demo".equals(jdbc.queryForObject("select current_database()",String.class)) || secret.length()<40 || secret.startsWith("dev-") || key.length()<32 || key.startsWith("dev-"))) throw new IllegalStateException("Recruiter access requires an isolated demo database and dedicated strong secrets");
  if(prod){
   if(demo||secret.length()<40||secret.startsWith("dev-")||key.length()<32||key.startsWith("dev-"))throw new IllegalStateException("Production requires demo disabled and strong JWT and integration secrets");
   if(email.isBlank()||email.endsWith("@example.com")||password.length()<16)throw new IllegalStateException("Configure dedicated bootstrap administrator");
   jdbc.update("insert into app_user(employee_id,full_name,email,password_hash,role,active) values('BPP-BOOTSTRAP','Portal Administrator',?,?,'SUPER_ADMIN',true) on conflict(email) do nothing",email,encoder.encode(password));
   jdbc.update("update app_user set active=false where email in ('admin@example.com','viewer@example.com','copycat.admin@example.com','counterfeit.admin@example.com','rnd@example.com')");
  }else if(demo){new ResourceDatabasePopulator(new ClassPathResource("demo/cases.sql")).execute(ds);}
 };
 }
}
