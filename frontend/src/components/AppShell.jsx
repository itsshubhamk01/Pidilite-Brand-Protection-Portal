import { NavLink, useLocation, useNavigate } from 'react-router-dom';
import { useMemo, useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import {
  LayoutDashboard, FileStack, PlusCircle, LogOut, Users, Settings2, Database, Table2,
  Workflow, PlugZap, ShieldCheck, ClipboardList, Bell, BarChart3, Bot, Search,
  ChevronDown, Menu, X, Sparkles, LifeBuoy, Moon, Sun
} from 'lucide-react';

const roleLabel={SUPER_ADMIN:'Super Admin',COPYCAT_ADMIN:'Copycat Admin',COUNTERFEIT_ADMIN:'Counterfeit Admin',RND:'R&D Reviewer',VIEWER:'Employee / Requester'};
const accessLabel={SUPER_ADMIN:'P0 · Critical',COPYCAT_ADMIN:'P1 · Operational',COUNTERFEIT_ADMIN:'P1 · Operational',RND:'P2 · Specialist',VIEWER:'P3 · Requester'};

export default function AppShell({children}){
  const {user,logout,theme,setTheme}=useAuth(); const navigate=useNavigate(); const location=useLocation();
  const [mobileOpen,setMobileOpen]=useState(false); const [profileOpen,setProfileOpen]=useState(false);
  const isAdmin=['SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN'].includes(user?.role), isSuper=user?.role==='SUPER_ADMIN';
  const nav=useMemo(()=>[
    {group:'Workspace',items:[
      ['Dashboard','/dashboard',LayoutDashboard],['Cases','/cases',FileStack],
      ...(user?.role!=='RND'?[['Report a case','/cases/new',PlusCircle]]:[]),
      ['Notifications','/notifications',Bell],['Reports','/reports',BarChart3],['AI Assistant','/assistant',Bot]
    ]},
    ...(isSuper?[{group:'Administration',items:[
      ['Users','/admin/users',Users],['Master Data','/admin/master-data',Database],['Workflow Configuration','/admin/workflow',Workflow],
      ['Integrations','/admin/integrations',PlugZap],['Audit Logs','/admin/audit',ClipboardList],['Delegation & Absence','/admin/delegations',LifeBuoy],['Database Explorer','/admin/database',Table2],['System Settings','/admin/settings',Settings2]
    ]}]:[])
  ],[isAdmin,isSuper,user?.role]);
  const [search,setSearch]=useState('');
  useEffect(()=>{const shortcut=e=>{if((e.ctrlKey||e.metaKey)&&e.key==='k'){e.preventDefault();document.getElementById('global-search')?.focus()}};window.addEventListener('keydown',shortcut);return()=>window.removeEventListener('keydown',shortcut)},[]);
  const signOut=()=>{logout();navigate('/login')};
  return <div className="app-bg min-h-screen text-slate-900">
    <div className="ambient ambient-one"/><div className="ambient ambient-two"/>
    <aside className={`app-sidebar ${mobileOpen?'mobile-open':''}`}>
      <div className="px-5 py-5 flex items-center justify-between border-b border-slate-200/80">
        <div><div className="brand-lockup"><img src="/pidilite-logo.png" alt="Pidilite"/><span className="brand-status">INTERNAL</span></div><div className="brand-kicker">PIDILITE BRAND PROTECTION PORTAL</div></div>
        <button className="icon-btn lg:hidden" onClick={()=>setMobileOpen(false)}><X size={18}/></button>
      </div>
      <nav className="flex-1 px-3 py-5 overflow-y-auto">{nav.map(group=><div key={group.group} className="mb-6"><div className="px-3 mb-2 nav-heading">{group.group}</div>{group.items.map(([label,to,Icon])=><NavLink key={to} to={to} onClick={()=>setMobileOpen(false)} className={({isActive})=>`nav-link ${isActive?'nav-link-active':''}`}><Icon size={17}/><span>{label}</span></NavLink>)}</div>)}</nav>
      <div className="px-4 py-4 border-t border-slate-200/80">
        <div className="profile-mini"><div className="avatar">{user?.fullName?.slice(0,1)}</div><div className="min-w-0 flex-1"><div className="text-sm font-semibold truncate">{user?.fullName}</div><div className="text-xs text-slate-500 truncate">{roleLabel[user?.role]||user?.role} · {accessLabel[user?.role]}</div></div><button title="Sign out" onClick={signOut} className="icon-btn border-0 bg-transparent"><LogOut size={16}/></button></div>
      </div>
    </aside>
    <div className="app-main">
      <header className="topbar"><div className="flex items-center gap-3"><button className="icon-btn lg:hidden" onClick={()=>setMobileOpen(true)}><Menu size={18}/></button><form className="search-chip hidden md:flex" onSubmit={e=>{e.preventDefault();navigate("/cases?q="+encodeURIComponent(search))}}><Search size={16}/><input id="global-search" className="bg-transparent w-full outline-none" placeholder="Search cases, products, IDs…" value={search} onChange={e=>setSearch(e.target.value)}/><kbd>Ctrl K</kbd></form></div><div className="flex items-center gap-2"><button className="top-icon" title="Switch theme" onClick={()=>setTheme(theme==='dark'?'light':'dark').catch(()=>{})}>{theme==='dark'?<Sun size={17}/>:<Moon size={17}/>}</button><button className="top-icon" onClick={()=>navigate('/assistant')} title="AI Assistant"><Sparkles size={17}/></button><button className="top-icon" onClick={()=>navigate('/notifications')} title="Notifications"><Bell size={17}/></button><div className="relative"><button className="profile-button" onClick={()=>setProfileOpen(!profileOpen)}><span className="avatar avatar-sm">{user?.fullName?.slice(0,1)}</span><span className="hidden sm:block text-sm font-semibold">{user?.fullName?.split(' ')[0]}</span><ChevronDown size={14}/></button>{profileOpen&&<div className="profile-menu"><div className="px-3 py-2 border-b border-slate-100"><div className="font-semibold text-sm">{user?.fullName}</div><div className="text-xs text-slate-500 mt-0.5">{roleLabel[user?.role]} · {accessLabel[user?.role]}</div></div><button className="profile-menu-item" onClick={()=>navigate("/profile")}>My profile & settings</button><button onClick={()=>{setProfileOpen(false);signOut()}} className="profile-menu-item"><LogOut size={15}/> Sign out</button></div>}</div></div></header>
      <main className="content-area">{children}</main>
      <footer className="footer"><span>Pidilite Brand Protection Portal</span><span>Developed by Shubham Kadam</span><span className="hidden sm:inline">•</span><span className="hidden sm:inline">Security & audit enabled</span></footer>
    </div>
  </div>
}
