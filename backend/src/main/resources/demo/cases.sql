INSERT INTO case_record (case_code,category,original_category,source,requester_id,title,description,priority,status,current_owner_id,current_queue,created_date,updated_date,closed_date,product,brand,location,subcategory,issue_type,confidentiality)
SELECT 'DEMO-'||lpad(i::text,3,'0'),cat,cat,'PORTAL',v.id,
 'Fictional demo: ' || (ARRAY['Similar label artwork','Suspicious packaging seal','Unverified retailer listing','Imitation trade dress','Inconsistent batch marking'])[1+(i-1)%5] || ' #'||i,
 'Synthetic training record only. No actual allegation or company investigation.',(ARRAY['LOW','MEDIUM','HIGH','CRITICAL'])[1+(i-1)%4],st,
 CASE WHEN st IN ('RND_ASSIGNED','RND_IN_REVIEW') THEN rnd.id WHEN st='SUBMITTED' THEN NULL ELSE a.id END,
 CASE WHEN st IN ('RND_ASSIGNED','RND_IN_REVIEW') THEN 'RND' ELSE cat||'_ADMIN' END,
 now()-(i*3||' days')::interval,now()-(i||' days')::interval,CASE WHEN st='CLOSED' THEN now()-(i||' days')::interval END,
 'Demo adhesive '||((i%5)+1),'Fictional sample brand',(ARRAY['Pune','Mumbai','Solapur','Nashik','Nagpur'])[1+(i-1)%5],'Training sample','Packaging review','INTERNAL'
FROM generate_series(1,25) i
CROSS JOIN LATERAL (SELECT CASE WHEN (i/3)%2=0 THEN 'COPYCAT' ELSE 'COUNTERFEIT' END cat,(ARRAY['SUBMITTED','RECEIVED','TRIAGED','ASSIGNED','RND_ASSIGNED','RND_IN_REVIEW','PENDING_APPROVAL','ACTION_IN_PROGRESS','CLOSED','REJECTED','ON_HOLD','PENDING_REQUESTER'])[1+(i-1)%12] st) scope
JOIN app_user v ON v.email='viewer@example.com'
JOIN app_user rnd ON rnd.email='rnd@example.com'
JOIN app_user a ON a.role=cat||'_ADMIN' AND a.email IN ('copycat.admin@example.com','counterfeit.admin@example.com')
ON CONFLICT(case_code) DO NOTHING;
INSERT INTO audit_log(case_id,actor_id,action,field_name,new_value,stage,created_date)
SELECT c.id,c.requester_id,'CASE_CREATED','demo','Fictional sample import','RECEIVING',c.created_date FROM case_record c WHERE c.case_code LIKE 'DEMO-%' AND NOT EXISTS(SELECT 1 FROM audit_log l WHERE l.case_id=c.id);
INSERT INTO notification(user_id,case_id,event_type,message,created_date,channel,delivery_status)
SELECT c.requester_id,c.id,'DEMO_CASE','Fictional case '||c.case_code||' · '||c.status,c.updated_date,'PORTAL','DELIVERED'
FROM case_record c WHERE c.case_code LIKE 'DEMO-%' AND NOT EXISTS(SELECT 1 FROM notification n WHERE n.case_id=c.id AND n.event_type='DEMO_CASE');
INSERT INTO case_rnd_review(case_id,reviewer_id,review_status,started_date)
SELECT c.id,c.current_owner_id,'IN_REVIEW',c.updated_date FROM case_record c WHERE c.case_code LIKE 'DEMO-%' AND c.status='RND_IN_REVIEW' AND NOT EXISTS(SELECT 1 FROM case_rnd_review r WHERE r.case_id=c.id);
INSERT INTO case_approval(case_id,approver_id,level,decision,due_date)
SELECT c.id,u.id,1,'PENDING',now()+interval '2 days' FROM case_record c JOIN app_user u ON u.email='admin@example.com' WHERE c.case_code LIKE 'DEMO-%' AND c.status='PENDING_APPROVAL' AND NOT EXISTS(SELECT 1 FROM case_approval a WHERE a.case_id=c.id);
INSERT INTO case_action(case_id,performed_by_id,action_type,action_status,outcome,performed_date)
SELECT c.id,c.current_owner_id,'DIRECT_CLOSE','COMPLETED','Fictional demonstration closure',c.closed_date FROM case_record c WHERE c.case_code LIKE 'DEMO-%' AND c.status='CLOSED' AND NOT EXISTS(SELECT 1 FROM case_action a WHERE a.case_id=c.id);
INSERT INTO sla_timer(case_id,timer_type,started_date,due_date)
SELECT c.id,'OVERALL_RESOLUTION',c.created_date,now()+interval '7 days' FROM case_record c WHERE c.case_code LIKE 'DEMO-%' AND c.status NOT IN('CLOSED','REJECTED','WITHDRAWN','CANCELLED') AND NOT EXISTS(SELECT 1 FROM sla_timer s WHERE s.case_id=c.id);
UPDATE case_record SET sla_due_date=(SELECT s.due_date FROM sla_timer s WHERE s.case_id=case_record.id AND s.timer_type='OVERALL_RESOLUTION' LIMIT 1) WHERE case_code LIKE 'DEMO-%' AND sla_due_date IS NULL;
