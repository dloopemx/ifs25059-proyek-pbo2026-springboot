import React, { useEffect, useRef, useState } from 'react';
import { Bot, X, Send, Sparkles, UserRound, RotateCcw } from 'lucide-react';
import { apiRequest } from '../lib/api';
import { useAuth } from '../context/AuthContext';

type Message = { role: 'assistant' | 'user'; text: string; mode?: string };
const starter: Message = { role: 'assistant', text: 'Halo! Saya COMPETIA Assistant. Saya bisa membantu mencari arah kompetisi, menyusun strategi persiapan, dan membentuk tim. Apa yang sedang kamu rencanakan?' };

export const AiAssistantWidget: React.FC = () => {
  const { assistantOpen, setAssistantOpen, user } = useAuth();
  const [messages, setMessages] = useState<Message[]>([starter]);
  const [input, setInput] = useState('');
  const [busy, setBusy] = useState(false);
  const bottomRef = useRef<HTMLDivElement | null>(null);
  useEffect(() => { bottomRef.current?.scrollIntoView({ behavior: 'smooth' }); }, [messages, assistantOpen]);

  const send = async (text?: string) => {
    const message = (text ?? input).trim();
    if (!message || busy) return;
    setMessages((old) => [...old, { role: 'user', text: message }]); setInput(''); setBusy(true);
    try {
      const result = await apiRequest<{ reply: string; mode: string }>('/api/assistant/chat', { method: 'POST', json: { message } });
      setMessages((old) => [...old, { role: 'assistant', text: result.reply, mode: result.mode }]);
    } catch (err: any) {
      setMessages((old) => [...old, { role: 'assistant', text: err?.message || 'Maaf, layanan sedang tidak tersedia. Coba lagi sebentar.' }]);
    } finally { setBusy(false); }
  };
  return <>
    <button onClick={() => setAssistantOpen(!assistantOpen)} aria-label="Buka AI Assistant" className="fixed bottom-5 right-5 z-[70] flex h-14 w-14 items-center justify-center rounded-2xl bg-gradient-to-br from-[#1976D2] to-[#00B4D8] text-white shadow-2xl shadow-sky-950/50 transition hover:-translate-y-1 hover:brightness-110"><Bot className="h-6 w-6" /><span className="absolute -right-1 -top-1 h-3.5 w-3.5 rounded-full border-2 border-[#0B1320] bg-emerald-400" /></button>
    {assistantOpen && <div className="fixed bottom-24 right-5 z-[80] flex h-[min(620px,calc(100vh-8rem))] w-[min(390px,calc(100vw-2.5rem))] flex-col overflow-hidden rounded-3xl border border-white/10 bg-[#101D30] shadow-2xl shadow-black/60">
      <div className="flex items-center justify-between border-b border-white/10 bg-[#14243A] px-4 py-4"><div className="flex items-center gap-3"><div className="flex h-10 w-10 items-center justify-center rounded-xl bg-sky-500/15 text-sky-300"><Sparkles className="h-5 w-5" /></div><div><div className="text-sm font-extrabold text-white">COMPETIA Assistant</div><div className="mt-0.5 text-[10px] text-emerald-300">Online · {user ? `Hi, ${user.fullName.split(' ')[0]}` : 'Guest mode'}</div></div></div><div className="flex gap-1"><button onClick={() => setMessages([starter])} title="Mulai percakapan baru" className="rounded-lg p-2 text-slate-400 hover:bg-white/10 hover:text-white"><RotateCcw className="h-4 w-4" /></button><button onClick={() => setAssistantOpen(false)} title="Tutup" className="rounded-lg p-2 text-slate-400 hover:bg-white/10 hover:text-white"><X className="h-4 w-4" /></button></div></div>
      <div className="flex-1 space-y-4 overflow-y-auto px-4 py-4">
        {messages.map((item, index) => <div key={index} className={`flex gap-2.5 ${item.role === 'user' ? 'flex-row-reverse' : ''}`}><div className={`flex h-7 w-7 shrink-0 items-center justify-center rounded-lg ${item.role === 'assistant' ? 'bg-sky-500/15 text-sky-300' : 'bg-white/10 text-slate-200'}`}>{item.role === 'assistant' ? <Bot className="h-4 w-4" /> : <UserRound className="h-4 w-4" />}</div><div className={`max-w-[84%] rounded-2xl px-3.5 py-3 text-xs leading-relaxed ${item.role === 'assistant' ? 'rounded-tl-md border border-white/5 bg-slate-900/80 text-slate-200' : 'rounded-tr-md bg-sky-600 text-white'}`}><p className="whitespace-pre-wrap">{item.text}</p>{item.mode && <div className="mt-2 border-t border-white/10 pt-1.5 text-[9px] uppercase tracking-wider text-slate-500">{item.mode === 'OPENAI_COMPATIBLE' ? 'AI Assistant' : 'Panduan dasar'}</div>}</div></div>)}
        {busy && <div className="flex items-center gap-2 pl-9 text-xs text-slate-400"><span className="h-1.5 w-1.5 animate-pulse rounded-full bg-sky-400" /><span className="h-1.5 w-1.5 animate-pulse rounded-full bg-sky-400 [animation-delay:150ms]" /><span className="h-1.5 w-1.5 animate-pulse rounded-full bg-sky-400 [animation-delay:300ms]" /> COMPETIA sedang berpikir...</div>}
        <div ref={bottomRef} />
      </div>
      {messages.length === 1 && <div className="flex flex-wrap gap-2 px-4 pb-3">{['Rekomendasi kompetisi', 'Bagaimana membentuk tim?', 'Buat rencana persiapan'].map((item) => <button key={item} onClick={() => void send(item)} className="rounded-full border border-sky-400/20 bg-sky-400/5 px-3 py-1.5 text-[10px] font-semibold text-sky-200 transition hover:bg-sky-400/10">{item}</button>)}</div>}
      <form onSubmit={(e) => { e.preventDefault(); void send(); }} className="flex items-center gap-2 border-t border-white/10 bg-slate-950/30 p-3"><input value={input} onChange={(e) => setInput(e.target.value)} disabled={busy} placeholder="Tanyakan tentang kompetisi..." className="min-w-0 flex-1 rounded-xl border border-white/10 bg-white/5 px-3.5 py-3 text-xs text-white outline-none placeholder:text-slate-500 focus:border-sky-400/50" /><button disabled={!input.trim() || busy} aria-label="Kirim pesan" className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-sky-600 text-white transition hover:bg-sky-500 disabled:cursor-not-allowed disabled:opacity-40"><Send className="h-4 w-4" /></button></form>
      <div className="px-4 pb-3 text-center text-[9px] text-slate-600">Pastikan detail deadline dan persyaratan diverifikasi melalui penyelenggara resmi.</div>
    </div>}
  </>;
};
