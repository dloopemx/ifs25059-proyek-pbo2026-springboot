import React, { useState } from 'react';
import {
  Sparkles,
  Loader2,
  Trophy,
  Users,
  User,
  Clock,
  Award,
  Terminal,
  Copy,
  Check,
  AlertCircle,
  Save,
  History,
} from 'lucide-react';
import { SplitTextHeading } from './SplitTextHeading';
import { apiRequest } from '../lib/api';
import { useAuth } from '../context/AuthContext';

export interface CompetitionRecommendation {
  title: string;
  organizer: string;
  category: string;
  scope: string;
  format: string;
  matchScore: number;
  estimatedPrepTime: string;
  prizePool: string;
  entryFee: string;
  reason: string;
  winningStrategy: string;
  soloAdvantage?: string;
  recommendedTeamSize?: number;
  suggestedRoles?: string[];
  tags?: string[];
}

interface SavedSet {
  id: number;
  savedAt: string;
  recommendationsJson: string;
}

interface SavedPayload {
  engineMode?: string;
  generatedPrompt?: string;
  recommendations?: CompetitionRecommendation[];
}

function parseSaved(item: SavedSet): SavedPayload {
  try { return JSON.parse(item.recommendationsJson) as SavedPayload; } catch { return {}; }
}

interface AiMatcherSectionProps {
  selectedTracks: string[];
  onToggleTrack: (track: string) => void;
}

const ALL_TRACKS = [
  'Software & AI Hackathons',
  'UI/UX & Product Design',
  'Scientific Essays & Papers',
  'Business Plan & Case Study',
  'Data Science & Kaggle Tracks',
  'Last-Minute & Free Entry',
];

export const AiMatcherSection: React.FC<AiMatcherSectionProps> = ({
  selectedTracks,
  onToggleTrack,
}) => {
  const { user, openAuth } = useAuth();
  const [studentName, setStudentName] = useState('Demitrya Oktavio');
  const [educationLevel, setEducationLevel] = useState('Undergraduate (S1 / D4)');
  const [majorOrTrack, setMajorOrTrack] = useState('Informatics / Computer Science');
  const [customSkills, setCustomSkills] = useState(
    'Java, Python, C, React, UI/UX Prototyping (Figma/Stitch), Academic Essay Writing'
  );
  const [teamPreference, setTeamPreference] = useState<'ANY' | 'INDIVIDUAL' | 'TEAM'>('ANY');
  const [targetScope, setTargetScope] = useState<'National & Global' | 'National' | 'Global'>(
    'National & Global'
  );

  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [recommendations, setRecommendations] = useState<CompetitionRecommendation[]>([]);
  const [promptPreview, setPromptPreview] = useState<string>('');
  const [engineMode, setEngineMode] = useState<string>('');
  const [fallbackReason, setFallbackReason] = useState<string>('');
  const [copiedPrompt, setCopiedPrompt] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saveMessage, setSaveMessage] = useState('');
  const [savedSets, setSavedSets] = useState<SavedSet[]>([]);
  const [showSaved, setShowSaved] = useState(false);
  const [loadingSaved, setLoadingSaved] = useState(false);

  const handleGenerate = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setErrorMsg(null);
    setFallbackReason('');
    setSaveMessage('');

    const payload = {
      studentName,
      educationLevel,
      majorOrTrack,
      interests:
        selectedTracks.length > 0
          ? selectedTracks
          : ['Software & AI Hackathons', 'UI/UX & Product Design'],
      customSkills,
      teamPreference,
      targetScope,
    };

    try {
      // The shared API client routes this call to the configured backend.
      // The backend treats this read-only matching endpoint as CSRF-exempt.
      const data = await apiRequest<{
        recommendations?: CompetitionRecommendation[];
        generatedPrompt?: string;
        engineMode?: string;
        fallbackReason?: string;
      }>(`/api/recommendations/match`, {
        method: 'POST',
        json: payload,
      });
      setRecommendations(data.recommendations || []);
      setPromptPreview(data.generatedPrompt || '');
      setEngineMode(data.engineMode || '');
      setFallbackReason(data.fallbackReason || '');
    } catch (err: any) {
      setErrorMsg(
        err?.message ||
          'Failed to reach Spring Boot backend at port 8081. Ensure mvn spring-boot:run is running.'
      );
    } finally {
      setLoading(false);
    }
  };

  const handleSaveRecommendations = async () => {
    if (!recommendations.length) return;
    if (!user) {
      openAuth('login');
      setSaveMessage('Masuk ke akun COMPETIA untuk menyimpan hasil rekomendasi.');
      return;
    }
    setSaving(true);
    setSaveMessage('');
    try {
      await apiRequest('/api/recommendations/save', {
        method: 'POST',
        json: {
          recommendationsJson: JSON.stringify({
            engineMode,
            generatedPrompt: promptPreview,
            recommendations,
          }),
        },
      });
      setSaveMessage('Hasil rekomendasi berhasil disimpan ke akun Anda.');
      if (showSaved) await loadSaved();
    } catch (err: any) {
      setSaveMessage(err?.message || 'Hasil rekomendasi gagal disimpan.');
    } finally {
      setSaving(false);
    }
  };

  const loadSaved = async () => {
    if (!user) { openAuth('login'); return; }
    setLoadingSaved(true);
    try {
      setSavedSets(await apiRequest<SavedSet[]>('/api/recommendations/saved'));
      setShowSaved(true);
    } catch (err: any) {
      setSaveMessage(err?.message || 'Riwayat rekomendasi gagal dimuat.');
    } finally {
      setLoadingSaved(false);
    }
  };

  const openSaved = (item: SavedSet) => {
    const data = parseSaved(item);
    setRecommendations(data.recommendations || []);
    setPromptPreview(data.generatedPrompt || '');
    setEngineMode(data.engineMode || '');
    setFallbackReason('');
    setSaveMessage(`Menampilkan rekomendasi tersimpan (${new Date(item.savedAt).toLocaleString('id-ID')}).`);
  };

  const handleCopyPrompt = () => {
    if (!promptPreview) return;
    navigator.clipboard.writeText(promptPreview);
    setCopiedPrompt(true);
    setTimeout(() => setCopiedPrompt(false), 2000);
  };

  return (
    <section
      id="matcher"
      className="py-20 md:py-28 bg-[hsl(var(--surface-dark))] text-white relative overflow-hidden"
    >
      <div className="mx-auto max-w-7xl px-6 relative z-10">
        <div className="max-w-3xl mb-12 space-y-3">
          <div className="inline-flex items-center gap-2 text-xs font-bold uppercase tracking-widest text-sky-400">
            <Sparkles className="h-4 w-4" />
            <span>AI RECOMMENDATION STUDIO</span>
          </div>
          <SplitTextHeading
            as="h2"
            text={'Generate Your Personalized\nCompetition Roadmap'}
            highlightWords={['Personalized']}
            className="font-extrabold text-[clamp(1.8rem,3vw,2.8rem)] tracking-[-0.025em] leading-[1.2] text-white"
          />
          <p className="text-slate-300 text-base leading-relaxed">
            Configure your student profile below. Our Java Spring Boot + AI recommendation engine evaluates semantic skill fit and generates 6 tailored competition matches.
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
          {/* Form Column */}
          <form
            onSubmit={handleGenerate}
            className="lg:col-span-5 rounded-2xl border border-white/15 bg-slate-900/90 p-6 md:p-7 shadow-2xl space-y-5"
          >
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-1.5">
                Student Name
              </label>
              <input
                type="text"
                value={studentName}
                onChange={(e) => setStudentName(e.target.value)}
                required
                className="w-full rounded-xl border border-white/15 bg-white/5 px-4 py-2.5 text-sm text-white placeholder-slate-500 focus:border-sky-400 focus:outline-none"
              />
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-1.5">
                  Education Level
                </label>
                <select
                  value={educationLevel}
                  onChange={(e) => setEducationLevel(e.target.value)}
                  className="w-full rounded-xl border border-white/15 bg-slate-800 px-3.5 py-2.5 text-sm text-white focus:border-sky-400 focus:outline-none"
                >
                  <option value="High School (SMA / SMK / MA)">High School (SMA / SMK)</option>
                  <option value="Undergraduate (S1 / D4)">Undergraduate (S1 / D4)</option>
                  <option value="Diploma (D3)">Diploma (D3)</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-1.5">
                  Target Arena Scope
                </label>
                <select
                  value={targetScope}
                  onChange={(e) => setTargetScope(e.target.value as any)}
                  className="w-full rounded-xl border border-white/15 bg-slate-800 px-3.5 py-2.5 text-sm text-white focus:border-sky-400 focus:outline-none"
                >
                  <option value="National & Global">National &amp; Global</option>
                  <option value="National">National (Indonesia)</option>
                  <option value="Global">International / Global</option>
                </select>
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-1.5">
                Academic Major / Study Track
              </label>
              <input
                type="text"
                value={majorOrTrack}
                onChange={(e) => setMajorOrTrack(e.target.value)}
                required
                placeholder="e.g., Informatics, Information Systems, Industrial Engineering"
                className="w-full rounded-xl border border-white/15 bg-white/5 px-4 py-2.5 text-sm text-white placeholder-slate-500 focus:border-sky-400 focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">
                Preferred Competition Tracks
              </label>
              <div className="flex flex-wrap gap-2">
                {ALL_TRACKS.map((track) => {
                  const active = selectedTracks.includes(track);
                  return (
                    <button
                      type="button"
                      key={track}
                      onClick={() => onToggleTrack(track)}
                      className={`rounded-lg px-3 py-1.5 text-xs font-medium transition border ${
                        active
                          ? 'border-sky-400 bg-sky-500/20 text-sky-200'
                          : 'border-white/10 bg-white/5 text-slate-400 hover:bg-white/10'
                      }`}
                    >
                      {track}
                    </button>
                  );
                })}
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-1.5">
                Technical &amp; Creative Skills
              </label>
              <textarea
                rows={3}
                value={customSkills}
                onChange={(e) => setCustomSkills(e.target.value)}
                placeholder="List programming languages, design tools, research experience..."
                className="w-full rounded-xl border border-white/15 bg-white/5 px-4 py-2.5 text-sm text-white placeholder-slate-500 focus:border-sky-400 focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">
                Participation Format
              </label>
              <div className="grid grid-cols-3 gap-2">
                {(['ANY', 'INDIVIDUAL', 'TEAM'] as const).map((fmt) => (
                  <button
                    type="button"
                    key={fmt}
                    onClick={() => setTeamPreference(fmt)}
                    className={`rounded-xl py-2 text-xs font-bold border transition ${
                      teamPreference === fmt
                        ? 'border-sky-400 bg-sky-500/20 text-white'
                        : 'border-white/10 bg-white/5 text-slate-400 hover:bg-white/10'
                    }`}
                  >
                    {fmt === 'ANY' ? 'Balanced Mix' : fmt === 'INDIVIDUAL' ? 'Solo Only' : 'Team Only'}
                  </button>
                ))}
              </div>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-[#1976D2] to-[#0096C7] px-6 py-3.5 text-sm font-bold text-white shadow-lg shadow-sky-600/25 transition hover:brightness-110 disabled:opacity-60"
            >
              {loading ? (
                <>
                  <Loader2 className="h-4 w-4 animate-spin" />
                  <span>Analyzing Profile with AI Engine...</span>
                </>
              ) : (
                <>
                  <Sparkles className="h-4 w-4" />
                  <span>Generate 6 AI Recommendations</span>
                </>
              )}
            </button>
            {loading && (
              <div className="h-1.5 w-full overflow-hidden rounded-full bg-white/10" role="progressbar" aria-label="AI sedang menganalisis profil">
                <div className="h-full w-2/5 animate-[pulse_1.2s_ease-in-out_infinite] rounded-full bg-sky-400" />
              </div>
            )}

            {user && (
              <div className="rounded-xl border border-white/10 bg-white/[0.03] p-3">
                <button id="saved-recommendations-toggle" type="button" onClick={() => (showSaved ? setShowSaved(false) : void loadSaved())} className="inline-flex items-center gap-2 text-xs font-semibold text-sky-300 hover:text-sky-200">
                  <History className="h-3.5 w-3.5" /> {loadingSaved ? 'Memuat riwayat...' : showSaved ? 'Sembunyikan rekomendasi tersimpan' : 'Lihat rekomendasi tersimpan'}
                </button>
                {showSaved && (
                  <ul className="mt-3 space-y-2">
                    {savedSets.length === 0 && <li className="text-xs text-slate-500">Belum ada rekomendasi yang disimpan.</li>}
                    {savedSets.map((item) => {
                      const data = parseSaved(item);
                      return (
                        <li key={item.id}>
                          <button type="button" onClick={() => openSaved(item)} className="flex w-full items-center justify-between gap-3 rounded-lg border border-white/10 bg-slate-950/40 px-3 py-2 text-left text-xs text-slate-300 hover:border-sky-400/40">
                            <span>{new Date(item.savedAt).toLocaleString('id-ID')}</span>
                            <span className="text-slate-500">{(data.recommendations || []).length} rekomendasi · {data.engineMode || '-'}</span>
                          </button>
                        </li>
                      );
                    })}
                  </ul>
                )}
              </div>
            )}

            {errorMsg && (
              <div className="rounded-xl border border-rose-500/40 bg-rose-500/10 p-3.5 text-xs text-rose-200 flex items-start gap-2">
                <AlertCircle className="h-4 w-4 text-rose-400 shrink-0 mt-0.5" />
                <span>{errorMsg}</span>
              </div>
            )}
          </form>

          {/* Results Column */}
          <div className="lg:col-span-7 space-y-6">
            {recommendations.length === 0 && !loading ? (
              <div className="rounded-2xl border border-dashed border-white/15 bg-white/[0.02] p-12 text-center space-y-3">
                <Trophy className="h-10 w-10 text-sky-400 mx-auto opacity-80" />
                <h3 className="text-lg font-bold text-white">Ready to Match Your Potential</h3>
                <p className="text-sm text-slate-400 max-w-md mx-auto">
                  Click <span className="text-sky-300 font-semibold">Generate 6 AI Recommendations</span> to get ranked competitions, match scores, and winning strategies.
                </p>
              </div>
            ) : (
              <div className="grid grid-cols-1 gap-5">
                {fallbackReason && (
                  <div className="rounded-xl border border-amber-400/25 bg-amber-400/10 px-4 py-3 text-xs leading-relaxed text-amber-100" role="status">
                    {fallbackReason}
                  </div>
                )}
                {engineMode && (
                  <div className="text-xs text-slate-400 flex items-center justify-between px-1">
                    <span>Showing {recommendations.length} ranked matches</span>
                    <span className="rounded-md bg-white/5 px-2.5 py-1 font-mono text-[11px] text-sky-300">
                      Engine: {engineMode}
                    </span>
                  </div>
                )}
                {recommendations.length > 0 && (
                  <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-sky-400/15 bg-sky-400/5 p-3">
                    <p className="text-xs text-slate-300" role="status">{saveMessage || 'Periksa hasil preview, lalu simpan rekomendasi ke akun Anda.'}</p>
                    <button type="button" onClick={() => void handleSaveRecommendations()} disabled={saving} className="inline-flex items-center gap-2 rounded-lg bg-sky-600 px-3.5 py-2 text-xs font-bold text-white transition hover:bg-sky-500 disabled:opacity-60">
                      <Save className="h-3.5 w-3.5" /> {saving ? 'Menyimpan...' : 'Simpan Rekomendasi'}
                    </button>
                  </div>
                )}

                {recommendations.map((item, index) => (
                  <div
                    key={index}
                    className="rounded-2xl border border-white/15 bg-slate-900/80 p-6 shadow-lg transition hover:border-sky-400/50"
                  >
                    <div className="flex flex-wrap items-start justify-between gap-3 mb-3">
                      <div>
                        <div className="flex flex-wrap items-center gap-2 text-xs text-sky-400 font-semibold mb-1">
                          <span>{item.category}</span>
                          <span>•</span>
                          <span>{item.scope}</span>
                          <span>•</span>
                          <span className="inline-flex items-center gap-1">
                            {item.format === 'INDIVIDUAL' ? (
                              <>
                                <User className="h-3 w-3" /> Solo
                              </>
                            ) : (
                              <>
                                <Users className="h-3 w-3" /> Team ({item.recommendedTeamSize || 3})
                              </>
                            )}
                          </span>
                        </div>
                        <h3 className="text-lg font-bold text-white">{item.title}</h3>
                        <div className="text-xs text-slate-400">Organized by {item.organizer}</div>
                      </div>

                      <div className="rounded-xl bg-emerald-500/15 border border-emerald-400/30 px-3.5 py-1.5 text-right">
                        <div className="text-sm font-extrabold text-emerald-300">
                          {item.matchScore}% Match
                        </div>
                        <div className="text-[10px] text-emerald-200/80">{item.entryFee}</div>
                      </div>
                    </div>

                    <p className="text-sm text-slate-300 leading-relaxed mb-4">{item.reason}</p>

                    <div className="rounded-xl bg-sky-950/50 border border-sky-500/20 p-3.5 mb-4">
                      <div className="text-xs font-bold text-sky-300 mb-1">
                        Winning Rubric Strategy
                      </div>
                      <p className="text-xs text-slate-300 leading-relaxed">
                        {item.winningStrategy}
                      </p>
                    </div>

                    {item.format === 'TEAM' && item.suggestedRoles && item.suggestedRoles.length > 0 && (
                      <div className="mb-4 text-xs text-slate-300">
                        <span className="font-semibold text-slate-400">Suggested Team Roles: </span>
                        {item.suggestedRoles.join(' • ')}
                      </div>
                    )}

                    {item.format === 'INDIVIDUAL' && item.soloAdvantage && (
                      <div className="mb-4 text-xs text-emerald-300/90">
                        <span className="font-semibold">Solo Advantage: </span>
                        {item.soloAdvantage}
                      </div>
                    )}

                    <div className="flex flex-wrap items-center justify-between gap-3 pt-3 border-t border-white/10 text-xs text-slate-400">
                      <div className="flex items-center gap-4">
                        <span className="inline-flex items-center gap-1">
                          <Clock className="h-3.5 w-3.5 text-amber-400" />
                          {item.estimatedPrepTime}
                        </span>
                        <span className="inline-flex items-center gap-1 text-slate-300">
                          <Award className="h-3.5 w-3.5 text-sky-400" />
                          {item.prizePool}
                        </span>
                      </div>

                      {item.tags && item.tags.length > 0 && (
                        <div className="flex flex-wrap gap-1.5">
                          {item.tags.map((tag, tIdx) => (
                            <span
                              key={tIdx}
                              className="rounded-md bg-white/5 px-2 py-0.5 text-[11px] text-slate-300"
                            >
                              #{tag}
                            </span>
                          ))}
                        </div>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            )}

            {/* Prompt Engineering Inspector */}
            {promptPreview && (
              <div className="rounded-2xl border border-white/15 bg-slate-950 p-5">
                <div className="flex items-center justify-between mb-3">
                  <div className="flex items-center gap-2 text-xs font-bold text-sky-400">
                    <Terminal className="h-4 w-4" />
                    <span>LIVE PROMPT ENGINEERING PAYLOAD (JAVA BACKEND)</span>
                  </div>
                  <button
                    type="button"
                    onClick={handleCopyPrompt}
                    className="inline-flex items-center gap-1.5 rounded-lg bg-white/10 px-3 py-1 text-xs font-medium text-slate-200 hover:bg-white/15"
                  >
                    {copiedPrompt ? (
                      <>
                        <Check className="h-3.5 w-3.5 text-emerald-400" />
                        <span>Copied</span>
                      </>
                    ) : (
                      <>
                        <Copy className="h-3.5 w-3.5" />
                        <span>Copy Prompt</span>
                      </>
                    )}
                  </button>
                </div>
                <pre className="max-h-56 overflow-auto rounded-xl bg-black/60 p-4 text-[11px] text-slate-300 font-mono whitespace-pre-wrap">
                  {promptPreview}
                </pre>
              </div>
            )}
          </div>
        </div>
      </div>
    </section>
  );
};
