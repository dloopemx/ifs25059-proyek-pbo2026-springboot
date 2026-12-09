import React, { useEffect, useRef } from 'react';
import gsap from 'gsap';
import { ArrowRight, Sparkles, Trophy, Cpu, Layers, CheckCircle2 } from 'lucide-react';
import { SplitTextHeading } from './SplitTextHeading';

interface HeroProps {
  onStartMatching: () => void;
  onExploreTracks: () => void;
}

export const Hero: React.FC<HeroProps> = ({ onStartMatching, onExploreTracks }) => {
  const heroRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    const el = heroRef.current;
    if (!el) return;

    const ctx = gsap.context(() => {
      gsap.fromTo(
        '.hero-fade',
        { y: 24, opacity: 0 },
        {
          y: 0,
          opacity: 1,
          duration: 0.75,
          ease: 'power3.out',
          stagger: 0.1,
          delay: 0.25,
        }
      );

      gsap.to('.hero-float-slow', {
        y: -10,
        duration: 3.2,
        repeat: -1,
        yoyo: true,
        ease: 'sine.inOut',
      });
    }, el);

    return () => ctx.revert();
  }, []);

  return (
    <section
      ref={heroRef}
      className="relative overflow-hidden bg-[hsl(var(--surface-dark))] text-white pt-28 pb-20 md:pt-36 md:pb-28"
    >
      <div
        className="pointer-events-none absolute inset-0 opacity-25"
        style={{
          backgroundImage:
            'radial-gradient(circle at 22% 20%, rgba(25, 118, 210, 0.42), transparent 45%), radial-gradient(circle at 80% 70%, rgba(0, 180, 216, 0.25), transparent 45%)',
        }}
      />
      <div
        className="pointer-events-none absolute inset-0 opacity-[0.07]"
        style={{
          backgroundImage:
            'linear-gradient(to right, #ffffff 1px, transparent 1px), linear-gradient(to bottom, #ffffff 1px, transparent 1px)',
          backgroundSize: '48px 48px',
        }}
      />

      <div className="relative mx-auto max-w-7xl px-6 grid grid-cols-1 lg:grid-cols-12 gap-12 items-center">
        <div className="lg:col-span-7 space-y-6">
          <div className="hero-fade inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/5 px-4 py-1.5 text-xs font-semibold tracking-wide text-sky-300 backdrop-blur-md">
            <Sparkles className="h-3.5 w-3.5 text-sky-400" />
            <span>AI-POWERED STUDENT COMPETITION ENGINE</span>
          </div>

          <SplitTextHeading
            as="h1"
            triggerOnLoad
            stagger={0.08}
            text={'Discover\nYour Winning\nCompetitions.'}
            highlightWords={['Competitions.']}
            className="font-extrabold text-[clamp(2.5rem,5vw,4.35rem)] tracking-[-0.03em] leading-[1.08] text-white"
          />

          <p className="hero-fade max-w-2xl text-base md:text-lg text-slate-300 leading-relaxed">
            COMPETIA analyzes your academic major, technical stack, creative tools, and team preference
            to match you with high-impact national &amp; global competitions—complete with rubric-aligned winning strategies.
          </p>

          <div className="hero-fade flex flex-wrap items-center gap-4 pt-2">
            <button
              onClick={onStartMatching}
              className="group inline-flex items-center gap-2.5 rounded-xl bg-gradient-to-r from-[#1976D2] to-[#0096C7] px-6 py-3.5 text-sm font-bold text-white shadow-lg shadow-sky-600/25 transition hover:brightness-110 active:scale-[0.99]"
            >
              <span>Launch AI Matcher</span>
              <ArrowRight className="h-4 w-4 transition-transform group-hover:translate-x-1" />
            </button>

            <button
              onClick={onExploreTracks}
              className="inline-flex items-center gap-2 rounded-xl border border-white/15 bg-white/5 px-6 py-3.5 text-sm font-semibold text-slate-200 transition hover:bg-white/10"
            >
              <span>Explore 6 Core Tracks</span>
            </button>
          </div>

          <div className="hero-fade grid grid-cols-3 gap-4 pt-6 border-t border-white/10 max-w-lg">
            <div>
              <div className="text-2xl font-extrabold text-white">96%</div>
              <div className="text-xs text-slate-400">Semantic Skill Fit</div>
            </div>
            <div>
              <div className="text-2xl font-extrabold text-sky-400">6 Tracks</div>
              <div className="text-xs text-slate-400">National &amp; Global</div>
            </div>
            <div>
              <div className="text-2xl font-extrabold text-emerald-400">Solo / Team</div>
              <div className="text-xs text-slate-400">Adaptive Strategy</div>
            </div>
          </div>
        </div>

        <div className="lg:col-span-5">
          <div className="hero-float-slow relative rounded-2xl border border-white/15 bg-slate-900/80 p-6 shadow-2xl backdrop-blur-xl">
            <div className="flex items-center justify-between border-b border-white/10 pb-4 mb-5">
              <div className="flex items-center gap-2.5">
                <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-sky-500/20 text-sky-400">
                  <Trophy className="h-5 w-5" />
                </div>
                <div>
                  <div className="text-xs font-semibold text-sky-400">TOP AI MATCH #1</div>
                  <div className="text-sm font-bold text-white">GEMASTIK — Software &amp; AI Track</div>
                </div>
              </div>
              <span className="rounded-full bg-emerald-500/20 border border-emerald-400/30 px-3 py-1 text-xs font-bold text-emerald-300">
                98% Match
              </span>
            </div>

            <div className="space-y-3 text-xs text-slate-300">
              <div className="rounded-xl bg-white/5 p-3.5 border border-white/10">
                <div className="font-semibold text-white mb-1 flex items-center gap-1.5">
                  <Cpu className="h-3.5 w-3.5 text-sky-400" />
                  <span>Profile Alignment</span>
                </div>
                <p className="text-slate-400 leading-relaxed">
                  Strong synergy between Informatics coursework, Python/Java engineering, and rapid UI prototyping.
                </p>
              </div>

              <div className="rounded-xl bg-white/5 p-3.5 border border-white/10">
                <div className="font-semibold text-white mb-1 flex items-center gap-1.5">
                  <Layers className="h-3.5 w-3.5 text-amber-400" />
                  <span>Winning Rubric Strategy</span>
                </div>
                <p className="text-slate-400 leading-relaxed">
                  Include live latency telemetry and real-world Indonesian SDG impact benchmarks in your demo video.
                </p>
              </div>

              <div className="flex items-center justify-between pt-2 text-[11px] text-slate-400">
                <span className="inline-flex items-center gap-1 text-emerald-400 font-medium">
                  <CheckCircle2 className="h-3.5 w-3.5" /> Free Registration
                </span>
                <span>Prep: 3–4 Weeks • National</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
};
