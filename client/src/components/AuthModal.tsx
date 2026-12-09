import React, { useEffect, useState } from 'react';
import { X, UserRound, ShieldCheck, LogOut, ImagePlus } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const AuthModal: React.FC = () => {
  const { user, authOpen, authMode, closeAuth, login, register, updateProfile, uploadPhoto, logout, openAuth } = useAuth();
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [university, setUniversity] = useState('');
  const [major, setMajor] = useState('');
  const [educationLevel, setEducationLevel] = useState('Undergraduate (S1 / D4)');
  const [skills, setSkills] = useState('');
  const [interests, setInterests] = useState('');
  const [busy, setBusy] = useState(false);
  const [photoBusy, setPhotoBusy] = useState(false);
  const [photoZoom, setPhotoZoom] = useState(false);
  const [zoomScale, setZoomScale] = useState(1);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const isProfile = authMode === 'profile';

  useEffect(() => {
    if (!authOpen) return;
    setError(''); setNotice(''); setPassword(''); setNewPassword(''); setPhotoZoom(false); setZoomScale(1);
    if (user) {
      setFullName(user.fullName || ''); setEmail(user.email || '');
      setUniversity(user.university || ''); setMajor(user.major || '');
      setEducationLevel(user.educationLevel || 'Undergraduate (S1 / D4)');
      setSkills(user.skills || ''); setInterests(user.interests || '');
    }
  }, [authOpen, authMode, user]);

  if (!authOpen) return null;
  const submit = async (event: React.FormEvent) => {
    event.preventDefault(); setBusy(true); setError(''); setNotice('');
    try {
      if (authMode === 'login') await login(email, password);
      else if (authMode === 'register') await register({ fullName, email, password, university, major });
      else await updateProfile({ fullName, university, major, educationLevel, skills, interests, newPassword });
    } catch (err: any) { setError(err?.message || 'Tidak dapat memproses permintaan.'); }
    finally { setBusy(false); }
  };
  const changePhoto = async (file?: File) => {
    if (!file) return;
    setError(''); setNotice('');
    if (!['image/jpeg', 'image/png', 'image/webp', 'image/gif'].includes(file.type)) {
      setError('Gunakan gambar JPG, PNG, WEBP, atau GIF.'); return;
    }
    if (file.size > 5 * 1024 * 1024) {
      setError('Ukuran foto maksimal 5 MB.'); return;
    }
    setPhotoBusy(true);
    try {
      await uploadPhoto(file);
      setNotice('Foto profil berhasil diperbarui.');
    } catch (err: any) {
      setError(err?.message || 'Foto profil gagal diunggah.');
    } finally {
      setPhotoBusy(false);
    }
  };
  const signOut = async () => {
    setBusy(true); setError('');
    try { await logout(); } catch (err: any) { setError(err?.message || 'Gagal keluar.'); }
    finally { setBusy(false); }
  };

  return (
    <div className="fixed inset-0 z-[100] flex items-center justify-center bg-slate-950/75 p-4 backdrop-blur-sm" onMouseDown={(e) => { if (e.target === e.currentTarget) closeAuth(); }}>
      <div className="relative max-h-[92vh] w-full max-w-lg overflow-y-auto rounded-3xl border border-white/10 bg-[#101D30] p-6 shadow-2xl shadow-black/50 sm:p-8">
        <button onClick={closeAuth} aria-label="Tutup" className="absolute right-4 top-4 rounded-xl border border-white/10 p-2 text-slate-400 transition hover:bg-white/10 hover:text-white"><X className="h-4 w-4" /></button>
        <div className="mb-6 flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-[#1976D2] to-[#00B4D8] text-white"><UserRound className="h-5 w-5" /></div>
          <div><div className="text-xs font-bold uppercase tracking-[0.18em] text-sky-400">COMPETIA ACCOUNT</div><h2 className="text-xl font-extrabold text-white">{isProfile ? 'Profil Mahasiswa' : authMode === 'register' ? 'Buat Akun Baru' : 'Selamat Datang Kembali'}</h2></div>
        </div>

        {!isProfile && <div className="mb-6 grid grid-cols-2 rounded-xl border border-white/10 bg-slate-950/40 p-1">
          <button onClick={() => openAuth('login')} className={`rounded-lg py-2 text-sm font-semibold transition ${authMode === 'login' ? 'bg-sky-500/20 text-sky-200' : 'text-slate-400 hover:text-white'}`}>Masuk</button>
          <button onClick={() => openAuth('register')} className={`rounded-lg py-2 text-sm font-semibold transition ${authMode === 'register' ? 'bg-sky-500/20 text-sky-200' : 'text-slate-400 hover:text-white'}`}>Daftar</button>
        </div>}

        <form onSubmit={submit} className="space-y-4">
          {(authMode === 'register' || isProfile) && <Field label="Nama lengkap"><input required maxLength={100} value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="Nama lengkap" className={inputClass} /></Field>}
          {!isProfile && <Field label="Email"><input id={authMode === 'login' ? 'login-username' : 'register-email'} name="username" autoComplete="username" type="email" required maxLength={190} value={email} onChange={(e) => setEmail(e.target.value)} placeholder="nama@email.com" className={inputClass} /></Field>}
          {!isProfile && <Field label="Password"><input id={authMode === 'login' ? 'login-password' : 'register-password'} name="password" autoComplete={authMode === 'login' ? 'current-password' : 'new-password'} type="password" required minLength={8} maxLength={72} value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Minimal 8 karakter" className={inputClass} /></Field>}
          {(authMode === 'register' || isProfile) && <>
            <Field label="Universitas / Institusi"><input maxLength={160} value={university} onChange={(e) => setUniversity(e.target.value)} placeholder="Nama kampus" className={inputClass} /></Field>
            <Field label="Program studi / jurusan"><input maxLength={160} value={major} onChange={(e) => setMajor(e.target.value)} placeholder="Contoh: Informatika" className={inputClass} /></Field>
          </>}
          {isProfile && <>
            <Field label="Foto profil">
              <div className="flex items-center gap-4 rounded-xl border border-white/10 bg-slate-950/30 p-3">
                {user?.photoPath ? <button type="button" onClick={() => setPhotoZoom(true)} aria-label="Perbesar foto profil" className="rounded-full focus:outline-none focus:ring-2 focus:ring-sky-400"><img src={user.photoPath} alt="Foto profil" className="h-14 w-14 rounded-full border border-white/10 object-cover" /></button> : <div className="flex h-14 w-14 items-center justify-center rounded-full bg-sky-500/15 text-sky-300"><UserRound className="h-6 w-6" /></div>}
                <div className="min-w-0 flex-1">
                  <label className="inline-flex cursor-pointer items-center gap-2 rounded-lg border border-white/15 px-3 py-2 text-xs font-semibold text-slate-200 transition hover:bg-white/10">
                    <ImagePlus className="h-4 w-4" /> {photoBusy ? 'Mengunggah...' : 'Pilih foto'}
                    <input type="file" accept="image/jpeg,image/png,image/webp,image/gif" className="sr-only" disabled={photoBusy} onChange={(event) => { void changePhoto(event.target.files?.[0]); event.currentTarget.value = ''; }} />
                  </label>
                  <p className="mt-1 text-[11px] text-slate-500">JPG, PNG, WEBP, atau GIF · Maksimal 5 MB</p>
                </div>
              </div>
            </Field>
            <Field label="Jenjang pendidikan"><select value={educationLevel} onChange={(e) => setEducationLevel(e.target.value)} className={inputClass}><option>Undergraduate (S1 / D4)</option><option>Diploma (D3)</option><option>High School (SMA / SMK)</option><option>Postgraduate (S2 / S3)</option></select></Field>
            <Field label="Password baru (opsional)"><input type="password" minLength={8} maxLength={72} value={newPassword} onChange={(e) => setNewPassword(e.target.value)} placeholder="Kosongkan bila tidak ingin mengganti password" className={inputClass} autoComplete="new-password" /></Field>
            <Field label="Keahlian"><textarea rows={2} maxLength={1200} value={skills} onChange={(e) => setSkills(e.target.value)} placeholder="Java, Python, UI/UX, public speaking..." className={inputClass} /></Field>
            <Field label="Minat kompetisi"><textarea rows={2} maxLength={1200} value={interests} onChange={(e) => setInterests(e.target.value)} placeholder="Hackathon, business case, essay..." className={inputClass} /></Field>
          </>}
          {error && <div role="alert" className="rounded-xl border border-rose-400/25 bg-rose-400/10 px-3 py-2 text-sm text-rose-200">{error}</div>}
          {notice && <div className="rounded-xl border border-emerald-400/25 bg-emerald-400/10 px-3 py-2 text-sm text-emerald-200">{notice}</div>}
          <button id={isProfile ? 'profile-submit' : authMode === 'login' ? 'login-submit' : 'register-submit'} type="submit" disabled={busy} className="flex w-full items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-[#1976D2] to-[#0096C7] px-5 py-3 text-sm font-bold text-white shadow-lg shadow-sky-900/30 transition hover:brightness-110 disabled:cursor-not-allowed disabled:opacity-60">
            {busy ? 'Memproses...' : isProfile ? <><ShieldCheck className="h-4 w-4" /> Simpan Profil</> : authMode === 'register' ? 'Buat Akun COMPETIA' : 'Masuk ke COMPETIA'}
          </button>
        </form>
        {isProfile && <div className="mt-4 border-t border-white/10 pt-4">
          <div className="mb-3 text-xs text-slate-400">Email akun: <span className="text-slate-200">{user?.email}</span></div>
          <button onClick={signOut} disabled={busy} className="inline-flex items-center gap-2 rounded-xl border border-rose-400/25 px-4 py-2.5 text-sm font-semibold text-rose-200 transition hover:bg-rose-400/10 disabled:opacity-50"><LogOut className="h-4 w-4" /> Keluar</button>
        </div>}
        {!isProfile && <p className="mt-5 flex items-start gap-2 text-xs leading-relaxed text-slate-500"><ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-emerald-400" /> Password disimpan dalam bentuk hash. Jangan gunakan password yang sama dengan akun penting lainnya.</p>}
      </div>
      {photoZoom && user?.photoPath && <div className="fixed inset-0 z-[120] flex items-center justify-center bg-slate-950/90 p-6 backdrop-blur-sm" role="dialog" aria-modal="true" aria-label="Pratinjau foto profil" onMouseDown={(event) => { if (event.target === event.currentTarget) { setPhotoZoom(false); setZoomScale(1); } }}><button type="button" onClick={() => { setPhotoZoom(false); setZoomScale(1); }} aria-label="Tutup pratinjau foto" className="absolute right-6 top-6 rounded-xl border border-white/15 bg-white/10 p-3 text-white hover:bg-white/20"><X className="h-5 w-5" /></button><div className="flex flex-col items-center gap-4"><img src={user.photoPath} alt="Foto profil diperbesar" onClick={() => setZoomScale((value) => (value === 1 ? 1.8 : 1))} style={{ transform: `scale(${zoomScale})`, transition: 'transform 200ms ease' }} className={`max-h-[70vh] max-w-[80vw] rounded-2xl object-contain shadow-2xl ${zoomScale === 1 ? 'cursor-zoom-in' : 'cursor-zoom-out'}`} /><button type="button" onClick={() => setZoomScale((value) => (value === 1 ? 1.8 : 1))} className="relative z-10 rounded-full border border-white/15 bg-white/10 px-4 py-1.5 text-xs font-semibold text-white hover:bg-white/20">Zoom {zoomScale.toFixed(1)}x · klik untuk {zoomScale === 1 ? 'perbesar' : 'perkecil'}</button></div></div>}
    </div>
  );
};

const inputClass = 'w-full rounded-xl border border-white/10 bg-slate-950/50 px-4 py-3 text-sm text-white outline-none transition placeholder:text-slate-600 focus:border-sky-400/60 focus:ring-2 focus:ring-sky-400/10';
const Field: React.FC<{ label: string; children: React.ReactNode }> = ({ label, children }) => <label className="block space-y-1.5"><span className="text-xs font-semibold uppercase tracking-wider text-slate-400">{label}</span>{children}</label>;
