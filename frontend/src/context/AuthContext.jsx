import { createContext, useContext, useState, useCallback, useEffect } from 'react';
import {api} from '../api/client';
import {connectLive} from '../utils/live';
import { login as loginApi } from '../api/auth';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('cp_user');
    return raw ? JSON.parse(raw) : null;
  });

  const [theme,setThemeState]=useState(()=>localStorage.getItem('bpp_theme')||'light');
  useEffect(()=>{document.documentElement.dataset.theme=theme;localStorage.setItem('bpp_theme',theme)},[theme]);
  useEffect(()=>{if(!user)return;const ctrl=new AbortController();connectLive(ctrl.signal);api.get('/api/workspace/preferences').then(r=>setThemeState(r.data.theme)).catch(()=>{});return()=>ctrl.abort()},[user?.userId]);
  const setTheme=async value=>{setThemeState(value);if(user)await api.put('/api/workspace/preferences',{theme:value});};
  const applySession = useCallback((data) => {
    if (typeof data?.token !== 'string' || !data.token || !data.role || !data.userId) throw new Error('Invalid session response');
    const userData = { fullName: data.fullName, role: data.role, userId: data.userId };
    localStorage.setItem('cp_token', data.token);
    localStorage.setItem('cp_user', JSON.stringify(userData));
    setUser(userData);
    return userData;
  }, []);

  const login=useCallback(async (email,password)=>applySession(await loginApi(email,password)),[applySession]);
  const recruiterLogin=useCallback(async role=>applySession((await api.post(`/api/auth/recruiter-access/${role}`)).data),[applySession]);

  const logout = useCallback(() => {
    localStorage.removeItem('cp_token');
    localStorage.removeItem('cp_user');
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, login, recruiterLogin, logout,theme,setTheme }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
