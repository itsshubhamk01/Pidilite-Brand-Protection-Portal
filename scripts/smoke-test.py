"""Run against LOCAL demo only, with the default sample accounts. Never against production."""
import json, time, urllib.request, urllib.error, os, uuid
BASE=os.environ.get("BPP_TEST_URL","http://localhost:8088")
def request(path,token=None,method='GET',body=None):
    headers={'Content-Type':'application/json'}
    if token: headers['Authorization']='Bearer '+token
    req=urllib.request.Request(BASE+path,data=None if body is None else json.dumps(body).encode(),headers=headers,method=method)
    with urllib.request.urlopen(req,timeout=10) as r:
        data=r.read()
        return json.loads(data) if data and 'json' in r.headers.get('Content-Type','') else data
for attempt in range(60):
    try:
        if request('/actuator/health')['status']=='UP': break
    except Exception: time.sleep(4)
else: raise RuntimeError("Portal health did not become UP")
def login(email):
    return request('/api/auth/login',method='POST',body={'email':email,'password':'ChangeMe123!'})['token']
admin=login('admin@example.com'); viewer=login('viewer@example.com'); copycat=login('copycat.admin@example.com')
summary=request('/api/reports/dashboard',admin)
assert summary['totalCases']>=25,summary
assert request('/api/cases?category=COUNTERFEIT',copycat)['totalElements']==0
assert request('/api/cases?category=COUNTERFEIT',viewer)['totalElements']>=0
assert request('/api/reports/dashboard?category=COUNTERFEIT',copycat)['totalCases']==0
assert '0 ' in request('/api/chatbot/query',copycat,'POST',{'question':'total counterfeit cases'})['answer']
payload={'category':'COUNTERFEIT','title':'Fictional smoke test '+uuid.uuid4().hex,'description':'Synthetic test case','priority':'MEDIUM'}
try: request('/api/cases',copycat,'POST',payload)
except urllib.error.HTTPError as e: assert e.code==403,e.code
else: raise AssertionError("Forbidden category submission succeeded")
request('/api/workspace/draft',viewer,'PUT',payload)
assert request('/api/workspace/draft',viewer)['form']['title']==payload['title']
created=None
try:
    created=request('/api/cases',viewer,'POST',payload)
    assert request('/api/cases/'+str(created['id']),viewer)['title']==payload['title']
    assert request('/api/cases?q='+uuid.uuid4().hex,viewer)['totalElements']==0
    assert request('/api/cases?category=COUNTERFEIT',copycat)['totalElements']==0
    assert request('/api/reports/dashboard',admin)['totalCases']==summary['totalCases']+1
    assert all('passwordHash' not in x for x in request('/api/notifications',viewer))
finally:
    request('/api/workspace/draft',viewer,'DELETE')
    if created: request('/api/cases/'+str(created['id'])+'/archive',admin,'POST',{'reason':'Synthetic smoke test cleanup'})
print('PASS: authentication, sample data, RBAC, draft persistence, case intake, search, dashboard synchronization, notification DTO')
