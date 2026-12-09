import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { Users, Plus, Search, UserPlus, CheckCircle2, Clock3, X, UsersRound, Check, Mail, Pencil, Trash2, AlertTriangle } from 'lucide-react';
import { apiRequest } from '../lib/api';
import { requireArray } from '../lib/arrayResponse';
import { useAuth } from '../context/AuthContext';

interface TeamPost {
  id: number; title: string; description: string; category: string; requiredSkills: string;
  lookingFor: string; maxMembers: number; currentMembers: number; ownerId: number; ownerName: string; createdAt: string;
}
const categories = ['Semua kategori', 'Software & AI Hackathons', 'UI/UX & Product Design', 'Scientific Essays & Papers', 'Business Plan & Case Study', 'Data Science & Kaggle Tracks', 'Lainnya'];

export const TeamFinderSection: React.FC = () => {
  const { user, openAuth } = useAuth();
  const [teams, setTeams] = useState<TeamPost[]>([]);
  const [applied, setApplied] = useState<number[]>([]);
  const [search, setSearch] = useState('');
  const [competitionCriteria, setCompetitionCriteria] = useState('');
  const [skillCriteria, setSkillCriteria] = useState('');
  const [category, setCategory] = useState('Semua kategori');
  const [sortOrder, setSortOrder] = useState<'newest' | 'oldest' | 'team-size'>('newest');
  const [showCreate, setShowCreate] = useState(false);
  const [editingTeam, setEditingTeam] = useState<TeamPost | null>(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [teamCategory, setTeamCategory] = useState(categories[1]);
  const [requiredSkills, setRequiredSkills] = useState('');
  const [lookingFor, setLookingFor] = useState('');
  const [maxMembers, setMaxMembers] = useState('4');
  const [joinTeam, setJoinTeam] = useState<TeamPost | null>(null);
  const [joinNote, setJoinNote] = useState('');
  const [managedTeam, setManagedTeam] = useState<TeamPost | null>(null);
  const [teamApplications, setTeamApplications] = useState<any[]>([]);
  const [pendingDelete, setPendingDelete] = useState<TeamPost | null>(null);

  const loadTeams = useCallback(async () => {
    try {
      const data = await apiRequest<TeamPost[]>('/api/teams');
      setTeams(requireArray<TeamPost>(data, '/api/teams'));
    } catch (err: any) { setError(err?.message || 'Gagal memuat daftar tim.'); }
  }, []);
  const loadApplications = useCallback(async () => {
    if (!user) { setApplied([]); return; }
    try {
      const data = await apiRequest<{ teamId: number; status: string }[]>('/api/teams/my-applications');
      setApplied(data.map((item) => item.teamId));
    } catch { setApplied([]); }
  }, [user]);
  useEffect(() => { void loadTeams(); }, [loadTeams]);
  useEffect(() => { void loadApplications(); }, [loadApplications]);

  const filteredTeams = useMemo(() => {
    const terms = (value: string) => value.toLowerCase().split(/[\s,;]+/).map((part) => part.trim()).filter(Boolean);
    const competitionTerms = terms(competitionCriteria);
    const skillTerms = terms(skillCriteria);
    const filtered = teams.filter((team) => {
      const allText = `${team.title} ${team.description} ${team.category} ${team.requiredSkills} ${team.lookingFor} ${team.ownerName}`.toLowerCase();
      const competitionText = `${team.title} ${team.description} ${team.category}`.toLowerCase();
      const skillsText = `${team.requiredSkills} ${team.lookingFor} ${team.description}`.toLowerCase();
      const matchesCompetition = competitionTerms.length === 0 || competitionTerms.some((term) => competitionText.includes(term));
      const matchesSkills = skillTerms.length === 0 || skillTerms.some((term) => skillsText.includes(term));
      return (!search || allText.includes(search.toLowerCase())) && matchesCompetition && matchesSkills
        && (category === 'Semua kategori' || team.category === category);
    });
    const timestamp = (value?: string) => {
      const parsed = value ? Date.parse(value) : 0;
      return Number.isNaN(parsed) ? 0 : parsed;
    };
    const relevance = (team: TeamPost) => {
      const competitionText = `${team.title} ${team.description} ${team.category}`.toLowerCase();
      const skillsText = `${team.requiredSkills} ${team.lookingFor} ${team.description}`.toLowerCase();
      return competitionTerms.filter((term) => competitionText.includes(term)).length
        + skillTerms.filter((term) => skillsText.includes(term)).length;
    };
    return filtered.sort((a, b) => {
      const newestFirst = timestamp(b.createdAt) - timestamp(a.createdAt);
      if ((competitionTerms.length || skillTerms.length) && relevance(a) !== relevance(b)) {
        return relevance(b) - relevance(a) || newestFirst;
      }
      if (sortOrder === 'team-size') return b.currentMembers - a.currentMembers || newestFirst;
      return sortOrder === 'newest' ? newestFirst : -newestFirst;
    });
  }, [teams, search, competitionCriteria, skillCriteria, category, sortOrder]);

  const summary = useMemo(() => {
    const open = teams.filter((team) => team.currentMembers < team.maxMembers);
    return [
      { id: 'summary-total', label: 'Total Tim', value: teams.length },
      { id: 'summary-open-slots', label: 'Slot Anggota Tersedia', value: open.reduce((sum, team) => sum + (team.maxMembers - team.currentMembers), 0) },
      { id: 'summary-full', label: 'Tim Sudah Penuh', value: teams.length - open.length },
      { id: 'summary-mine', label: user ? 'Tim Saya / Pengajuan Saya' : 'Masuk untuk melihat tim Anda', value: user ? `${teams.filter((team) => team.ownerId === user.id).length} / ${applied.length}` : '—' },
    ];
  }, [teams, applied, user]);

  const resetTeamForm = () => {
    setTitle(''); setDescription(''); setTeamCategory(categories[1]);
    setRequiredSkills(''); setLookingFor(''); setMaxMembers('4');
    setEditingTeam(null);
  };
  const openCreateForm = () => { resetTeamForm(); setShowCreate(true); };
  const openEditForm = (team: TeamPost) => {
    setEditingTeam(team); setTitle(team.title); setDescription(team.description);
    setTeamCategory(team.category); setRequiredSkills(team.requiredSkills || '');
    setLookingFor(team.lookingFor || ''); setMaxMembers(String(team.maxMembers));
    setShowCreate(true); setManagedTeam(null); setJoinTeam(null); setError('');
  };

  const submitTeam = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!user) { openAuth('login'); return; }
    setBusy(true); setError(''); setNotice('');
    const payload = { title, description, category: teamCategory, requiredSkills, lookingFor, maxMembers: Number(maxMembers) };
    try {
      if (editingTeam) {
        await apiRequest(`/api/teams/${editingTeam.id}`, { method: 'PUT', json: payload });
        setNotice('Posting tim berhasil diperbarui.');
      } else {
        await apiRequest('/api/teams', { method: 'POST', json: payload });
        setNotice('Tim berhasil dipublikasikan. Mahasiswa lain sekarang dapat mengajukan permintaan bergabung.');
      }
      resetTeamForm(); setShowCreate(false);
      await loadTeams();
    } catch (err: any) { setError(err?.message || (editingTeam ? 'Tidak dapat memperbarui tim.' : 'Tidak dapat membuat tim.')); }
    finally { setBusy(false); }
  };
  const deleteTeam = async (team: TeamPost) => {
    setPendingDelete(null); setError(''); setNotice('');
    try {
      await apiRequest(`/api/teams/${team.id}`, { method: 'DELETE' });
      setNotice('Posting tim berhasil dihapus.');
      if (managedTeam?.id === team.id) setManagedTeam(null);
      await loadTeams();
    } catch (err: any) { setError(err?.message || 'Tidak dapat menghapus posting tim.'); }
  };
  const manageTeam = async (team: TeamPost) => {
    setError(''); setManagedTeam(team); setTeamApplications([]);
    try { setTeamApplications(await apiRequest<any[]>(`/api/teams/${team.id}/applications`)); }
    catch (err: any) { setError(err?.message || 'Gagal memuat permintaan tim.'); }
  };
  const decideApplication = async (applicationId: number, status: 'ACCEPTED' | 'REJECTED') => {
    setError('');
    try {
      await apiRequest(`/api/teams/applications/${applicationId}/decision`, { method: 'PUT', json: { status } });
      if (managedTeam) await manageTeam(managedTeam);
      await loadTeams();
      setNotice(status === 'ACCEPTED' ? 'Anggota berhasil diterima ke dalam tim.' : 'Permintaan bergabung ditolak.');
    } catch (err: any) { setError(err?.message || 'Tidak dapat memproses permintaan.'); }
  };
  const applyToJoin = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!joinTeam) return;
    if (!user) { setJoinTeam(null); openAuth('login'); return; }
    setBusy(true); setError(''); setNotice('');
    try {
      await apiRequest(`/api/teams/${joinTeam.id}/join`, { method: 'POST', json: { note: joinNote } });
      setApplied((old) => [...old, joinTeam.id]); setNotice(`Permintaan bergabung ke “${joinTeam.title}” berhasil dikirim.`);
      setJoinTeam(null); setJoinNote('');
    } catch (err: any) { setError(err?.message || 'Permintaan bergabung gagal.'); }
    finally { setBusy(false); }
  };

  return (
    <section id="teams" className="scroll-mt-24 bg-[#0B1320] py-20 text-white md:py-24">
      <div className="mx-auto max-w-7xl px-6">
        <div className="mb-10 flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <div className="max-w-2xl space-y-3">
            <div className="inline-flex items-center gap-2 text-xs font-bold uppercase tracking-[0.18em] text-sky-400"><UsersRound className="h-4 w-4" /> COLLABORATION HUB</div>
            <h2 className="text-3xl font-extrabold tracking-tight text-white md:text-4xl">Find Your <span className="text-gradient-brand">Competition Team.</span></h2>
            <p className="text-sm leading-relaxed text-slate-400 md:text-base">Temukan rekan dengan keahlian yang saling melengkapi atau publikasikan kebutuhan tim untuk kompetisi berikutnya.</p>
          </div>
          <button onClick={() => user ? openCreateForm() : openAuth('login')} className="inline-flex items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-[#1976D2] to-[#0096C7] px-5 py-3 text-sm font-bold text-white shadow-lg shadow-sky-900/30 transition hover:brightness-110"><Plus className="h-4 w-4" /> Buat Tim</button>
        </div>

        <div className="mb-6 grid grid-cols-2 gap-3 lg:grid-cols-4">
          {summary.map((card) => <div key={card.id} id={card.id} className="rounded-2xl border border-white/10 bg-[#101D30] p-4"><div className="text-[11px] font-semibold uppercase tracking-wider text-slate-500">{card.label}</div><div className="mt-1 text-2xl font-extrabold text-white">{card.value}</div></div>)}
        </div>

        <div className="mb-6 grid gap-3 rounded-2xl border border-white/10 bg-[#101D30] p-4 md:grid-cols-2 xl:grid-cols-[1.2fr_1fr_1fr_220px_190px]">
          <label className="relative block"><Search className="absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" /><input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Cari nama tim atau deskripsi..." aria-label="Cari semua informasi tim" className="w-full rounded-xl border border-white/10 bg-slate-950/50 py-3 pl-10 pr-4 text-sm text-white outline-none placeholder:text-slate-600 focus:border-sky-400/60" /></label>
          <input value={competitionCriteria} onChange={(e) => setCompetitionCriteria(e.target.value)} placeholder="Kompetisi target (mis. GEMASTIK, hackathon)" aria-label="Kriteria kompetisi yang dicari" className="w-full rounded-xl border border-white/10 bg-slate-950/50 px-4 py-3 text-sm text-white outline-none placeholder:text-slate-600 focus:border-sky-400/60" />
          <input value={skillCriteria} onChange={(e) => setSkillCriteria(e.target.value)} placeholder="Skill/peran (mis. AI, UI/UX, backend)" aria-label="Skill atau peran yang dibutuhkan" className="w-full rounded-xl border border-white/10 bg-slate-950/50 px-4 py-3 text-sm text-white outline-none placeholder:text-slate-600 focus:border-sky-400/60" />
          <select value={category} onChange={(e) => setCategory(e.target.value)} aria-label="Filter kategori tim" className="rounded-xl border border-white/10 bg-slate-950/50 px-3 py-3 text-sm text-slate-200 outline-none focus:border-sky-400/60">{categories.map((item) => <option key={item}>{item}</option>)}</select>
          <select value={sortOrder} onChange={(e) => setSortOrder(e.target.value as typeof sortOrder)} aria-label="Urutkan daftar tim" className="rounded-xl border border-white/10 bg-slate-950/50 px-3 py-3 text-sm text-slate-200 outline-none focus:border-sky-400/60"><option value="newest">Terbaru</option><option value="oldest">Terlama</option><option value="team-size">Anggota terbanyak</option></select>
        </div>
        {(competitionCriteria || skillCriteria) && <p className="-mt-3 mb-5 text-xs text-slate-500">Hasil difilter berdasarkan kata kunci kompetisi dan keahlian/peran pada posting tim.</p>}
        {notice && <div className="mb-5 rounded-xl border border-emerald-400/20 bg-emerald-400/10 px-4 py-3 text-sm text-emerald-200">{notice}</div>}
        {error && <div className="mb-5 rounded-xl border border-rose-400/20 bg-rose-400/10 px-4 py-3 text-sm text-rose-200">{error}</div>}

        {filteredTeams.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-white/15 bg-white/[0.025] px-6 py-14 text-center">
            <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-sky-500/10 text-sky-300"><Users className="h-7 w-7" /></div>
            <h3 className="text-lg font-bold text-white">Belum ada tim yang cocok</h3><p className="mx-auto mt-2 max-w-md text-sm text-slate-400">Jadilah yang pertama membuat tim, atau ubah kata kunci dan kategori pencarian.</p>
            <button onClick={() => user ? openCreateForm() : openAuth('register')} className="mt-5 text-sm font-bold text-sky-300 hover:text-sky-200">Mulai bentuk tim <span aria-hidden="true">→</span></button>
          </div>
        ) : (
          <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
            {filteredTeams.map((team) => {
              const isOwner = user?.id === team.ownerId;
              const hasApplied = applied.includes(team.id);
              const full = team.currentMembers >= team.maxMembers;
              return <article key={team.id} className="flex flex-col rounded-2xl border border-white/10 bg-[#101D30] p-5 transition hover:-translate-y-1 hover:border-sky-400/35 hover:shadow-xl hover:shadow-sky-950/20">
                <div className="mb-4 flex items-start justify-between gap-3"><span className="rounded-full border border-sky-400/20 bg-sky-400/10 px-3 py-1 text-[10px] font-bold uppercase tracking-wide text-sky-200">{team.category}</span><span className="inline-flex items-center gap-1.5 text-xs text-slate-400"><Users className="h-3.5 w-3.5" /> {team.currentMembers}/{team.maxMembers}</span></div>
                <h3 className="text-lg font-bold text-white">{team.title}</h3><p className="mt-2 flex-1 text-sm leading-relaxed text-slate-400">{team.description}</p>
                {team.requiredSkills && <div className="mt-4"><div className="mb-1 text-[10px] font-bold uppercase tracking-wider text-slate-500">Skill yang dibutuhkan</div><p className="text-xs leading-relaxed text-slate-300">{team.requiredSkills}</p></div>}
                {team.lookingFor && <div className="mt-3"><div className="mb-1 text-[10px] font-bold uppercase tracking-wider text-slate-500">Mencari peran</div><p className="text-xs leading-relaxed text-slate-300">{team.lookingFor}</p></div>}
                <div className="mt-5 flex items-center justify-between border-t border-white/10 pt-4"><div><div className="text-xs font-semibold text-slate-200">{team.ownerName}</div><div className="mt-0.5 text-[10px] text-slate-500">Team leader</div></div>
                  {isOwner ? <div className="flex flex-wrap items-center gap-2"><button onClick={() => void manageTeam(team)} className="rounded-lg bg-emerald-400/10 px-3 py-2 text-xs font-semibold text-emerald-300 transition hover:bg-emerald-400/20">Kelola</button><button onClick={() => openEditForm(team)} aria-label={`Edit ${team.title}`} className="inline-flex items-center gap-1 rounded-lg border border-white/10 px-2.5 py-2 text-xs font-semibold text-slate-200 transition hover:bg-white/10"><Pencil className="h-3.5 w-3.5" /> Edit</button><button onClick={() => setPendingDelete(team)} aria-label={`Hapus ${team.title}`} className="inline-flex items-center gap-1 rounded-lg border border-rose-400/20 px-2.5 py-2 text-xs font-semibold text-rose-300 transition hover:bg-rose-400/10"><Trash2 className="h-3.5 w-3.5" /> Hapus</button></div> : hasApplied ? <span className="inline-flex items-center gap-1 rounded-lg bg-amber-400/10 px-3 py-2 text-xs font-semibold text-amber-200"><Clock3 className="h-3.5 w-3.5" /> Terkirim</span> : <button disabled={full} onClick={() => { if (!user) openAuth('login'); else setJoinTeam(team); }} className="inline-flex items-center gap-1.5 rounded-lg bg-sky-500/15 px-3 py-2 text-xs font-bold text-sky-200 transition hover:bg-sky-500/25 disabled:cursor-not-allowed disabled:opacity-40"><UserPlus className="h-3.5 w-3.5" /> {full ? 'Tim penuh' : 'Gabung'}</button>}
                </div>
              </article>;
            })}
          </div>
        )}
        <div className="mt-8 flex items-center justify-center gap-2 text-xs text-slate-500"><CheckCircle2 className="h-4 w-4 text-emerald-400" /> Permintaan bergabung dikirim ke pemilik tim untuk ditindaklanjuti.</div>
      </div>

      {(showCreate || joinTeam || managedTeam) && <div className="fixed inset-0 z-[90] flex items-center justify-center bg-slate-950/80 p-4 backdrop-blur-sm" onMouseDown={(e) => { if (e.target === e.currentTarget) { setShowCreate(false); setJoinTeam(null); setManagedTeam(null); resetTeamForm(); } }}>
        <div className="max-h-[90vh] w-full max-w-xl overflow-y-auto rounded-3xl border border-white/10 bg-[#101D30] p-6 shadow-2xl">
          <div className="mb-5 flex items-start justify-between"><div><div className="text-xs font-bold uppercase tracking-widest text-sky-400">TEAM FINDER</div><h3 className="mt-1 text-xl font-extrabold text-white">{showCreate ? (editingTeam ? 'Perbarui posting tim' : 'Publikasikan kebutuhan tim') : managedTeam ? `Kelola ${managedTeam.title}` : `Gabung ${joinTeam?.title}`}</h3></div><button onClick={() => { setShowCreate(false); setJoinTeam(null); setManagedTeam(null); resetTeamForm(); }} className="rounded-lg p-2 text-slate-400 hover:bg-white/10 hover:text-white"><X className="h-4 w-4" /></button></div>
          {managedTeam ? <div className="space-y-3">
            {teamApplications.length === 0 ? <div className="rounded-xl border border-dashed border-white/15 px-4 py-8 text-center text-sm text-slate-400">Belum ada permintaan bergabung untuk tim ini.</div> : teamApplications.map((application) => <div key={application.id} className="rounded-xl border border-white/10 bg-slate-950/40 p-4"><div className="flex items-start justify-between gap-3"><div><div className="font-bold text-white">{application.applicantName}</div><div className="mt-1 text-[10px] font-bold uppercase tracking-wider text-slate-500">{application.status}</div></div><Mail className="h-4 w-4 text-sky-300" /></div>{application.note && <p className="mt-3 whitespace-pre-wrap text-xs leading-relaxed text-slate-300">{application.note}</p>}{application.status === 'PENDING' && <div className="mt-4 flex gap-2"><button onClick={() => void decideApplication(application.id, 'ACCEPTED')} className="inline-flex items-center gap-1 rounded-lg bg-emerald-400/10 px-3 py-2 text-xs font-bold text-emerald-300 hover:bg-emerald-400/20"><Check className="h-3.5 w-3.5" /> Terima</button><button onClick={() => void decideApplication(application.id, 'REJECTED')} className="rounded-lg bg-rose-400/10 px-3 py-2 text-xs font-bold text-rose-300 hover:bg-rose-400/20">Tolak</button></div>}</div>)}
          </div> : showCreate ? <form onSubmit={submitTeam} className="space-y-4">
            <InputField label="Nama tim / kompetisi"><input required maxLength={120} value={title} onChange={(e) => setTitle(e.target.value)} className={fieldClass} placeholder="Contoh: Tim GEMASTIK AI" /></InputField>
            <InputField label="Deskripsi"><textarea required maxLength={1200} rows={3} value={description} onChange={(e) => setDescription(e.target.value)} className={fieldClass} placeholder="Ceritakan ide, target kompetisi, dan progres tim..." /></InputField>
            <InputField label="Kategori"><select value={teamCategory} onChange={(e) => setTeamCategory(e.target.value)} className={fieldClass}>{categories.slice(1).map((item) => <option key={item}>{item}</option>)}</select></InputField>
            <div className="grid gap-4 sm:grid-cols-2"><InputField label="Skill yang dibutuhkan"><input maxLength={500} value={requiredSkills} onChange={(e) => setRequiredSkills(e.target.value)} className={fieldClass} placeholder="Python, Figma, pitching..." /></InputField><InputField label="Peran yang dicari"><input maxLength={500} value={lookingFor} onChange={(e) => setLookingFor(e.target.value)} className={fieldClass} placeholder="Backend, designer..." /></InputField></div>
            <InputField label="Jumlah anggota maksimal"><select value={maxMembers} onChange={(e) => setMaxMembers(e.target.value)} className={fieldClass}>{[2,3,4,5,6,7,8,9,10].map((n) => <option key={n} value={n} disabled={!!editingTeam && n < editingTeam.currentMembers}>{n} orang</option>)}</select></InputField>
            <button disabled={busy} className="w-full rounded-xl bg-gradient-to-r from-[#1976D2] to-[#0096C7] px-5 py-3 text-sm font-bold text-white transition hover:brightness-110 disabled:opacity-60">{busy ? (editingTeam ? 'Menyimpan...' : 'Menerbitkan...') : (editingTeam ? 'Simpan Perubahan' : 'Publikasikan Tim')}</button>
          </form> : <form onSubmit={applyToJoin} className="space-y-4"><p className="text-sm leading-relaxed text-slate-400">Perkenalkan dirimu dan jelaskan kontribusi yang dapat kamu berikan kepada tim.</p><InputField label="Pesan untuk team leader"><textarea rows={4} maxLength={500} value={joinNote} onChange={(e) => setJoinNote(e.target.value)} className={fieldClass} placeholder="Saya tertarik bergabung karena... Keahlian yang dapat saya kontribusikan..." /></InputField><button disabled={busy} className="w-full rounded-xl bg-gradient-to-r from-[#1976D2] to-[#0096C7] px-5 py-3 text-sm font-bold text-white transition hover:brightness-110 disabled:opacity-60">{busy ? 'Mengirim...' : 'Kirim Permintaan Bergabung'}</button></form>}
          {error && <div role="alert" className="mt-4 rounded-xl border border-rose-400/25 bg-rose-400/10 px-3 py-2 text-xs text-rose-200">{error}</div>}
        </div>
      </div>}
      {pendingDelete && <div className="fixed inset-0 z-[95] flex items-center justify-center bg-slate-950/80 p-4 backdrop-blur-sm" role="dialog" aria-modal="true" aria-labelledby="confirm-delete-title" onMouseDown={(e) => { if (e.target === e.currentTarget) setPendingDelete(null); }}>
        <div className="w-full max-w-md rounded-3xl border border-rose-400/20 bg-[#101D30] p-6 shadow-2xl">
          <div className="flex items-start gap-3"><div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-rose-400/10 text-rose-300"><AlertTriangle className="h-5 w-5" /></div><div><h3 id="confirm-delete-title" className="text-lg font-extrabold text-white">Hapus posting tim?</h3><p className="mt-1 text-sm leading-relaxed text-slate-400">“{pendingDelete.title}” beserta semua permintaan bergabungnya akan dihapus permanen.</p></div></div>
          <div className="mt-6 flex justify-end gap-2"><button id="confirm-delete-cancel" type="button" onClick={() => setPendingDelete(null)} className="rounded-xl border border-white/10 px-4 py-2.5 text-sm font-semibold text-slate-200 hover:bg-white/10">Batal</button><button id="confirm-delete-ok" type="button" onClick={() => void deleteTeam(pendingDelete)} className="inline-flex items-center gap-2 rounded-xl bg-rose-500/80 px-4 py-2.5 text-sm font-bold text-white hover:bg-rose-500"><Trash2 className="h-4 w-4" /> Hapus</button></div>
        </div>
      </div>}
    </section>
  );
};

const fieldClass = 'w-full rounded-xl border border-white/10 bg-slate-950/50 px-4 py-3 text-sm text-white outline-none placeholder:text-slate-600 focus:border-sky-400/60';
const InputField: React.FC<{ label: string; children: React.ReactNode }> = ({ label, children }) => <label className="block space-y-1.5"><span className="text-xs font-semibold uppercase tracking-wider text-slate-400">{label}</span>{children}</label>;
