import { useState,useEffect } from 'react';
import {api} from '../api/client';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { ShieldCheck, LockKeyhole, Building2 } from 'lucide-react';
export default function LoginPage(){
 const {login,recruiterLogin}=useAuth(); const navigate=useNavigate(); const [email,setEmail]=useState('');const[password,setPassword]=useState('');const[error,setError]=useState('');const[loading,setLoading]=useState(false);
 const [recruiter,setRecruiter]=useState(false);
 useEffect(()=>{let mounted=true;api.get('/api/auth/recruiter-access').then(r=>{if(mounted)setRecruiter(r.data?.enabled===true)}).catch(()=>{});return()=>{mounted=false}},[]);
 const explore=async(role)=>{setError('');setLoading(true);try{await recruiterLogin(role);navigate('/dashboard')}catch(err){setError(err.response?.data?.message||'Unable to start recruiter session. Try again.')}finally{setLoading(false)}};
 const roles=[['SUPER_ADMIN','Super Admin','Governance and reporting'],['COPYCAT_ADMIN','Copycat Admin','Copycat case operations'],['COUNTERFEIT_ADMIN','Counterfeit Admin','Counterfeit investigations'],['RND','R&D Specialist','Assigned technical reviews'],['VIEWER','Requester / Viewer','Submit and track cases']];
 const submit=async(e)=>{e.preventDefault();setError('');setLoading(true);try{await login(email,password);navigate('/dashboard')}catch(err){setError(err.response?.data?.message || (!err.response ? 'Brand Protection Portal service is unavailable. Start the backend and try again.' : 'Sign in failed. Check your credentials.'))}finally{setLoading(false)}};
 return <div className="min-h-screen grid lg:grid-cols-[1.08fr_0.92fr] bg-slate-50">
  <section className="hidden lg:flex relative overflow-hidden bg-[#0c2344] text-white p-12 flex-col justify-between">
   <div className="absolute inset-0 opacity-10 bg-[radial-gradient(circle_at_top_right,#f2c13d,transparent_38%),radial-gradient(circle_at_bottom_left,#0046ad,transparent_40%)]"/>
   <div className="relative login-brand-card"><img src="/pidilite-logo.png" className="w-52" alt="Pidilite Industries Limited"/><p className="mt-3 text-xs tracking-[0.22em] text-white/60 uppercase">Pidilite Brand Protection Portal</p></div>
   <div className="relative max-w-xl"><div className="flex items-center gap-2 text-amber-300 mb-4"><ShieldCheck size={20}/><span className="text-sm font-semibold">Enterprise control plane</span></div><h1 className="font-display text-5xl leading-[1.05]">Every report,<br/>reviewed and on record.</h1><p className="mt-5 text-white/70 leading-7 max-w-lg">Centralised intake, category routing, R&amp;D review, action, documents, permissions and audit history in one governed workspace.</p></div>
   <div className="relative flex flex-wrap items-center gap-3 text-xs text-white/50"><span className="px-2.5 py-1 rounded-full bg-white/10 border border-white/10">Pidilite Industries Limited</span><span>Developed by Shubham Kadam</span></div>
  </section>
  <section className="flex items-center justify-center p-6 md:p-12"><div className="w-full max-w-md">
   <div className="lg:hidden mb-8"><img src="/pidilite-logo.png" className="w-48" alt="Pidilite Industries Limited"/><p className="text-xs text-slate-500 mt-2">Pidilite Brand Protection Portal</p></div>
   <div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.16em] text-[#0046ad]">Secure access</p><h2 className="font-display text-3xl mt-2">Sign in</h2><p className="text-sm text-slate-500 mt-2">Use your provisioned portal account to continue. Do not use your corporate password.</p></div>
   <form onSubmit={submit} className="space-y-5 bg-white border border-slate-200 rounded-2xl p-6 shadow-sm">
    <div><label className="field-label">Email</label><input autoComplete="username" type="email" required className="field-input" value={email} onChange={e=>setEmail(e.target.value)} placeholder="name@company.com"/></div>
    <div><label className="field-label">Password</label><input autoComplete="current-password" type="password" required className="field-input" value={password} onChange={e=>setPassword(e.target.value)} placeholder="••••••••"/></div>
    {error&&<div className="rounded-xl bg-red-50 border border-red-200 text-red-700 text-sm p-3 flex gap-2"><LockKeyhole size={16} className="mt-0.5 shrink-0"/><span>{error}</span></div>}
    <button disabled={loading} className="btn-primary w-full py-3">{loading?'Signing in…':'Sign in'}</button>
   </form>
   {recruiter&&<section className="mt-6 bg-white border border-slate-200 rounded-2xl shadow-sm p-5" aria-label="Recruiter access">
    <div className="flex items-center gap-2"><ShieldCheck size={18} className="text-[#0046ad]"/><h3 className="font-display text-lg text-slate-900">Explore the live portal</h3></div>
    <p className="text-xs text-slate-500 mt-2 leading-relaxed">Portfolio showcase by Shubham Kadam. Choose a role to enter a shared workspace with fictional records. No password required. Do not enter personal or company information. Access settings and file uploads are disabled.</p>
    <div className="mt-4 space-y-2">{roles.map(([role,label,description])=><button key={role} disabled={loading} onClick={()=>explore(role)} type="button" className="w-full flex items-center justify-between gap-3 text-left px-3 py-2.5 border border-slate-200 rounded-xl hover:bg-blue-50 hover:border-blue-200 disabled:opacity-60 transition"><span><span className="block text-sm font-semibold text-slate-900">{label}</span><span className="block text-xs text-slate-500">{description}</span></span><span className="text-xs font-bold text-[#0046ad] shrink-0">Explore →</span></button>)}</div>
    <p className="text-[11px] text-slate-500 mt-3">Shared sandbox • changes persist for other visitors • no affiliation implied.</p>
   </section>}
   <p className="mt-5 text-center text-xs text-slate-500">Developed by Shubham Kadam</p>
  </div></section>
 </div>
}
