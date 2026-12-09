import React from 'react';
import {
  Code2,
  Palette,
  FileText,
  Briefcase,
  Database,
  Zap,
  ArrowUpRight,
} from 'lucide-react';
import { SplitTextHeading } from './SplitTextHeading';

interface TracksGridProps {
  onSelectTrack: (trackName: string) => void;
}

const TRACKS = [
  {
    name: 'Software & AI Hackathons',
    badge: 'High Demand',
    description:
      'Build full-stack apps, LLM agents, and real-time prototypes for GEMASTIK, Imagine Cup, and national hackathons.',
    examples: 'GEMASTIK, Garuda Hacks, Microsoft Imagine Cup',
    icon: Code2,
    accent: 'from-blue-600 to-cyan-500',
  },
  {
    name: 'UI/UX & Product Design',
    badge: 'Portfolio Builder',
    description:
      'Craft user-centered mobile/web interfaces, design systems, and interactive Figma/Stitch prototypes.',
    examples: 'BINUS Study2Challenge, TISDC, UNITY UI/UX',
    icon: Palette,
    accent: 'from-indigo-600 to-sky-500',
  },
  {
    name: 'Scientific Essays & Papers',
    badge: 'Academic Prestige',
    description:
      'Author structured policy briefs, KTI, and literature-backed innovation proposals with strong SDG alignment.',
    examples: 'PKM-GFT, LKTIN Nasional, SEKPOL Essay',
    icon: FileText,
    accent: 'from-teal-600 to-emerald-500',
  },
  {
    name: 'Business Plan & Case Study',
    badge: 'Strategy & Pitch',
    description:
      'Design scalable startup models, unit economics, and go-to-market roadmaps for real industry cases.',
    examples: 'PKM-K, HSBC Business Case, Ganesha Business',
    icon: Briefcase,
    accent: 'from-amber-600 to-orange-500',
  },
  {
    name: 'Data Science & Kaggle Tracks',
    badge: 'Analytics & ML',
    description:
      'Solve predictive modeling, computer vision, and statistical forecasting challenges with Python.',
    examples: 'Satria Data, Kaggle Featured, Data Slayer',
    icon: Database,
    accent: 'from-purple-600 to-indigo-500',
  },
  {
    name: 'Last-Minute & Free Entry',
    badge: 'Zero Cost • Fast Prep',
    description:
      'Curated zero-fee competitions with 1–2 week preparation windows and verified finalist certificates.',
    examples: 'Poster Infografis, Web Design Sprint, Essay',
    icon: Zap,
    accent: 'from-rose-600 to-pink-500',
  },
];

export const TracksGrid: React.FC<TracksGridProps> = ({ onSelectTrack }) => {
  return (
    <section id="tracks" className="py-20 md:py-28 bg-slate-50">
      <div className="mx-auto max-w-7xl px-6">
        <div className="max-w-3xl mb-14 space-y-3">
          <div className="text-xs font-bold uppercase tracking-widest text-[#1976D2]">
            COMPETITION ARENAS
          </div>
          <SplitTextHeading
            as="h2"
            text={'Smart AI Matching\nAcross Top Student Tracks'}
            className="font-extrabold text-[clamp(1.8rem,3vw,2.8rem)] tracking-[-0.025em] leading-[1.2] text-[hsl(var(--surface-dark))]"
          />
          <p className="text-slate-600 text-base leading-relaxed">
            Select any track below to auto-populate the AI Matcher with curated competition categories tailored for high school and university students.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {TRACKS.map((track) => {
            const Icon = track.icon;
            return (
              <div
                key={track.name}
                onClick={() => onSelectTrack(track.name)}
                className="group cursor-pointer rounded-2xl border border-slate-200/90 bg-white p-6 shadow-sm transition-all duration-300 hover:-translate-y-1 hover:border-sky-300 hover:shadow-xl hover:shadow-sky-900/5"
              >
                <div className="flex items-start justify-between mb-5">
                  <div
                    className={`flex h-12 w-12 items-center justify-center rounded-xl bg-gradient-to-br ${track.accent} text-white shadow-md`}
                  >
                    <Icon className="h-6 w-6" />
                  </div>
                  <span className="rounded-full bg-slate-100 px-3 py-1 text-[11px] font-semibold text-slate-700">
                    {track.badge}
                  </span>
                </div>

                <h3 className="text-lg font-bold text-slate-900 mb-2 flex items-center justify-between">
                  <span>{track.name}</span>
                  <ArrowUpRight className="h-4 w-4 text-slate-400 transition-transform group-hover:translate-x-0.5 group-hover:-translate-y-0.5 group-hover:text-[#1976D2]" />
                </h3>

                <p className="text-sm text-slate-600 leading-relaxed mb-4">
                  {track.description}
                </p>

                <div className="pt-3 border-t border-slate-100 text-xs text-slate-500">
                  <span className="font-semibold text-slate-700">Arenas:</span> {track.examples}
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </section>
  );
};
