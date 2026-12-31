import {useEffect,useState} from 'react';
import {useNavigate} from 'react-router-dom';
import {useAuth} from '../context/AuthContext';
import {ShieldCheck, LoaderCircle, CheckCircle2, RefreshCw} from 'lucide-react';

const roles=[
 ['SUPER_ADMIN','Super Admin','Governance and reporting'],
 ['COPYCAT_ADMIN','Copycat Admin','Copycat case operations'],
 ['COUNTERFEIT_ADMIN','Counterfeit Admin','Counterfeit investigations'],
 ['RND','R&D Specialist','Assigned technical reviews'],
 ['VIEWER','Requester / Viewer','Submit and track cases']
];
const base=(import.meta.env.VITE_API_BASE_URL||'').replace(/\/$/,'');

export default function RecruiterLanding(){
 const {recruiterLogin}=useAuth();
 const navigate=useNavigate();
 const [status,setStatus]=useState('starting');
 const [attempt,setAttempt]=useState(0);
 const [busy,setBusy]=useState('');
 const [error,setError]=useState('');
 useEffect(()=>{
   let stopped=false,timer,controller;
   const deadline=Date.now()+300000;
   setStatus('starting');
   const check=async()=>{
     if(stopped)return;
     if(Date.now()>deadline){setStatus('retry');return;}
     if(document.hidden){timer=setTimeout(check,10000);return;}
     controller=new AbortController();
     const timeout=setTimeout(()=>controller.abort(),15000);
     try{
       const res=await fetch(base+'/api/auth/recruiter-access',{signal:controller.signal,cache:'no-store',headers:{Accept:'application/json'}});
       if(!res.ok)throw new Error('Service unavailable');
       const json=await res.json();
       if(stopped)return;
       if(json.enabled===true){setStatus('ready');return;}
       if(json.enabled===false){setStatus('disabled');return;}
       throw new Error('Unexpected response');
     }catch{
       if(!stopped)timer=setTimeout(check,10000);
     }finally{clearTimeout(timeout);}
   };
   check();
   return()=>{stopped=true;clearTimeout(timer);controller?.abort();};
 },[attempt]);
 const retry=()=>{setError('');setAttempt(x=>x+1);};
 const explore=async role=>{
   setBusy(role);setError('');
   try{await recruiterLogin(role);navigate('/dashboard');}
   catch{setError('Could not start the session. Check the server connection and try again.');setAttempt(x=>x+1);}
   finally{setBusy('');}
 };
 return <div className="min-h-screen grid lg:grid-cols-[1.08fr_0.92fr] bg-slate-50">
  <section className="hidden lg:flex relative overflow-hidden bg-[#0c2344] text-white p-12 flex-col justify-between">
   <div className="absolute inset-0 opacity-10 bg-[radial-gradient(circle_at_top_right,#f2c13d,transparent_38%),radial-gradient(circle_at_bottom_left,#0046ad,transparent_40%)]"/>
   <div className="relative login-brand-card"><img src="/pidilite-logo.png" className="w-52" alt="Pidilite Industries Limited"/><p className="mt-3 text-xs tracking-[0.22em] text-white/60 uppercase">Pidilite Brand Protection Portal</p></div>
   <div className="relative max-w-xl"><div className="flex items-center gap-2 text-amber-300 mb-4"><ShieldCheck size={20}/><span className="text-sm font-semibold">Enterprise case management</span></div><h1 className="font-display text-5xl leading-[1.05]">Every report,<br/>reviewed and on record.</h1><p className="mt-5 text-white/70 leading-7 max-w-lg">Centralised intake, category routing, R&amp;D review, action, documents, permissions and audit history in one governed workspace.</p></div>
   <div className="relative text-xs text-white/60">Independent portfolio showcase · Developed by Shubham Kadam</div>
  </section>
  <section className="flex items-center justify-center p-6 md:p-12"><div className="w-full max-w-md">
   <div className="lg:hidden mb-8"><img src="/pidilite-logo.png" className="w-48" alt="Pidilite Industries Limited"/><p className="text-xs text-slate-500 mt-2">Pidilite Brand Protection Portal</p></div>
   <div className="mb-6"><p className="text-xs font-bold uppercase tracking-[0.16em] text-[#0046ad]">Secure access</p><h2 className="font-display text-3xl mt-2">Explore the live portal</h2><p className="text-sm text-slate-500 mt-2">Select a role to access the fictional workspace. No password is required.</p></div>
   <div aria-live="polite" role="status" className="mb-5 rounded-xl border border-slate-200 bg-white px-4 py-3 flex items-start gap-3">
    {status==='ready'?<CheckCircle2 size={20} className="text-emerald-600 shrink-0"/>:status==='starting'?<LoaderCircle size={20} className="animate-spin text-[#0046ad] shrink-0"/>:<RefreshCw size={20} className="text-amber-600 shrink-0"/>}
    <div><div className="font-semibold text-sm">{status==='ready'?'Backend connected':status==='starting'?'Connecting to the cloud server':status==='disabled'?'Public access is disabled':'Server is taking longer than expected'}</div><p className="text-xs text-slate-500 mt-1">{status==='ready'?'Choose a role to continue.':status==='starting'?'The frontend is ready. Free cloud hosting may take a few minutes to wake the Java backend; this page will connect automatically.':status==='disabled'?'Recruiter access is not available on the configured backend.':'You can retry the connection without leaving this page.'}</p></div>
   </div>
   {(status==='retry'||status==='disabled')&&<button onClick={retry} className="btn-outline w-full mb-4"><RefreshCw size={15}/> Retry connection</button>}
   {error&&<div role="alert" className="mb-4 rounded-xl bg-red-50 border border-red-200 text-red-700 text-sm p-3">{error}</div>}
   <section aria-label="Recruiter access" className="bg-white border border-slate-200 rounded-2xl shadow-sm p-5">
    <div className="space-y-2">{roles.map(([role,label,description])=><button key={role} disabled={status!=='ready'||!!busy} onClick={()=>explore(role)} type="button" className="w-full flex items-center justify-between gap-3 text-left px-3 py-3 border border-slate-200 rounded-xl hover:bg-blue-50 hover:border-blue-200 disabled:opacity-60 transition"><span><span className="block text-sm font-semibold text-slate-900">{label}</span><span className="block text-xs text-slate-500">{description}</span></span><span className="text-xs font-bold text-[#0046ad] shrink-0">{busy===role?'Connecting…':'Explore →'}</span></button>)}</div>
    <p className="text-[11px] text-slate-500 mt-4 leading-relaxed">Shared fictional records. Changes persist for other visitors. Do not enter personal or company information. Access settings and file uploads are disabled. No affiliation or endorsement implied.</p>
   </section>
   <p className="mt-5 text-center text-xs text-slate-500">Developed by Shubham Kadam</p>
  </div></section>
 </div>;
}
