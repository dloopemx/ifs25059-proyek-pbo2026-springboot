import React from 'react';
import { Trophy, Sparkles } from 'lucide-react';

interface NavbarProps {
  onStartMatching: () => void;
  onExploreTracks: () => void;
}

export const Navbar: React.FC<NavbarProps> = ({ onStartMatching, onExploreTracks }) => {
  return (
    <header className="fixed top-0 inset-x-0 z-50 border-b border-white/10 bg-[#0B1320]/85 backdrop-blur-xl">
      <div className="mx-auto max-w-7xl px-6 h-16 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-[#1976D2] to-[#00B4D8] text-white shadow-md">
            <Trophy className="h-5 w-5" />
          </div>
          <span className="text-lg font-extrabold tracking-tight text-white">
            COMPETIA<span className="text-sky-400">.AI</span>
          </span>
        </div>

        <nav className="hidden md:flex items-center gap-8 text-sm font-medium text-slate-300">
          <button onClick={onExploreTracks} className="hover:text-white transition">
            Competition Tracks
          </button>
          <button onClick={onStartMatching} className="hover:text-white transition">
            AI Matcher Studio
          </button>
        </nav>

        <button
          onClick={onStartMatching}
          className="inline-flex items-center gap-1.5 rounded-xl bg-[#1976D2] px-4 py-2 text-xs font-bold text-white shadow hover:bg-sky-500 transition"
        >
          <Sparkles className="h-3.5 w-3.5" />
          <span>Match Now</span>
        </button>
      </div>
    </header>
  );
};
