import React from 'react';
import { Trophy } from 'lucide-react';

export const Footer: React.FC = () => {
  return (
    <footer className="border-t border-white/10 bg-[#080E18] py-10 text-slate-400 text-xs">
      <div className="mx-auto max-w-7xl px-6 flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="flex items-center gap-2 text-white font-bold">
          <Trophy className="h-4 w-4 text-sky-400" />
          <span>COMPETIA — AI Competition Recommendation System</span>
        </div>
        <div>Built with Java Spring Boot (OOP) &amp; React + TypeScript</div>
      </div>
    </footer>
  );
};
