import React from 'react';
import { Bot, LogIn, Sparkles, Users, UserRound, UserPlus, ShieldCheck } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const FeatureBar: React.FC = () => {
  const { user, openAuth, setAssistantOpen } = useAuth();
  // The React client runs inside the Vaadin root view (iframe), so open the Vaadin admin page in the top window.
  const openAdmin = () => { (window.top ?? window).location.href = '/admin-overview'; };
  const go = (id: string) => document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  return (
    <div className="relative z-40 bg-[#0B1320] pt-16">
      <div className="border-b border-white/10 bg-[#101D30]/95">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-6 py-3">
          <div className="flex flex-wrap items-center gap-2">
            <button onClick={() => go('matcher')} className="inline-flex items-center gap-2 rounded-lg border border-sky-400/25 bg-sky-500/10 px-3 py-2 text-xs font-semibold text-sky-200 transition hover:bg-sky-500/20">
              <Sparkles className="h-3.5 w-3.5" /> Smart Matching
            </button>
            <button onClick={() => go('teams')} className="inline-flex items-center gap-2 rounded-lg border border-white/10 bg-white/5 px-3 py-2 text-xs font-semibold text-slate-200 transition hover:bg-white/10">
              <Users className="h-3.5 w-3.5" /> Team Finder
            </button>
            <button onClick={() => setAssistantOpen(true)} className="inline-flex items-center gap-2 rounded-lg border border-white/10 bg-white/5 px-3 py-2 text-xs font-semibold text-slate-200 transition hover:bg-white/10">
              <Bot className="h-3.5 w-3.5" /> AI Assistant
            </button>
          </div>
          <div className="flex items-center gap-2">
            {user?.role === 'ADMIN' && (
              <button id="open-admin" onClick={openAdmin} className="inline-flex items-center gap-1.5 rounded-xl border border-amber-300/30 bg-amber-400/10 px-3 py-2 text-xs font-bold text-amber-100 transition hover:bg-amber-400/20">
                <ShieldCheck className="h-4 w-4" /> Admin
              </button>
            )}
            {user ? (
              <button id="open-profile" onClick={() => openAuth('profile')} className="inline-flex items-center gap-2 rounded-xl border border-sky-300/30 bg-sky-400/10 px-3 py-2 text-xs font-bold text-sky-100 transition hover:bg-sky-400/20">
                <UserRound className="h-4 w-4" /><span className="max-w-[130px] truncate">{user.fullName}</span>
              </button>
            ) : (
              <>
                <button id="open-login" onClick={() => openAuth('login')} className="inline-flex items-center gap-1.5 rounded-lg px-3 py-2 text-xs font-semibold text-slate-300 transition hover:text-white">
                  <LogIn className="h-3.5 w-3.5" /> Masuk
                </button>
                <button id="open-register" onClick={() => openAuth('register')} className="inline-flex items-center gap-1.5 rounded-lg bg-gradient-to-r from-[#1976D2] to-[#0096C7] px-3.5 py-2 text-xs font-bold text-white shadow-lg shadow-sky-900/30 transition hover:brightness-110">
                  <UserPlus className="h-3.5 w-3.5" /> Daftar
                </button>
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
