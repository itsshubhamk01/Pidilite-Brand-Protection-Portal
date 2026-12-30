import {useEffect,useRef} from 'react';
export function useLiveRefresh(load, dependencies=[]){
 const latest=useRef(load); latest.current=load;
 useEffect(()=>{
   let busy=false;
   const tick=async()=>{if(busy||document.hidden)return;busy=true;try{await latest.current();}catch(e){console.error('Refresh failed',e.message);}finally{busy=false;}};
   tick();
   const timer=setInterval(tick,15000);
   window.addEventListener('bpp:refresh',tick);
   window.addEventListener('focus',tick);
   return()=>{clearInterval(timer);window.removeEventListener('bpp:refresh',tick);window.removeEventListener('focus',tick);};
 },dependencies);
}
export async function connectLive(signal){
 const token=localStorage.getItem('cp_token');
 if(!token)return;
 while(!signal.aborted){
  try{
   const response=await fetch((import.meta.env.VITE_API_BASE_URL||'')+'/api/live',{headers:{Authorization:'Bearer '+token},signal});
   if(!response.ok||!response.body)throw new Error('Stream unavailable');
   const reader=response.body.getReader();const decoder=new TextDecoder();let buffer='';
   while(!signal.aborted){
    const {done,value}=await reader.read();if(done)break;
    buffer+=decoder.decode(value,{stream:true});
    const frames=buffer.split(/\r?\n\r?\n/);buffer=frames.pop();
    if(frames.some(f=>f.includes('event:refresh')||f.includes('event: refresh')))window.dispatchEvent(new Event('bpp:refresh'));
   }
  }catch(e){if(signal.aborted)return;}
  if(!signal.aborted)await new Promise(r=>setTimeout(r,3000));
 }
}
