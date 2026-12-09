import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { apiRequest } from '../lib/api';

export interface StudentUser {
  id: number;
  fullName: string;
  email: string;
  university?: string;
  major?: string;
  educationLevel?: string;
  skills?: string;
  interests?: string;
  createdAt?: string;
  role?: 'ADMIN' | 'USER';
  photoPath?: string;
}
interface AuthContextValue {
  user: StudentUser | null;
  authOpen: boolean;
  authMode: 'login' | 'register' | 'profile';
  assistantOpen: boolean;
  loadingUser: boolean;
  openAuth: (mode?: 'login' | 'register' | 'profile') => void;
  closeAuth: () => void;
  setAssistantOpen: (open: boolean) => void;
  login: (email: string, password: string) => Promise<StudentUser>;
  register: (payload: { fullName: string; email: string; password: string; university: string; major: string }) => Promise<StudentUser>;
  updateProfile: (payload: Partial<StudentUser> & { fullName: string; newPassword?: string }) => Promise<StudentUser>;
  uploadPhoto: (file: File) => Promise<StudentUser>;
  logout: () => Promise<void>;
}
const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<StudentUser | null>(null);
  const [authOpen, setAuthOpen] = useState(false);
  const [authMode, setAuthMode] = useState<'login' | 'register' | 'profile'>('login');
  const [assistantOpen, setAssistantOpen] = useState(false);
  const [loadingUser, setLoadingUser] = useState(true);

  const refreshUser = useCallback(async () => {
    try { setUser(await apiRequest<StudentUser>('/api/auth/me')); }
    catch { setUser(null); }
    finally { setLoadingUser(false); }
  }, []);
  useEffect(() => { void refreshUser(); }, [refreshUser]);

  const openAuth = useCallback((mode: 'login' | 'register' | 'profile' = 'login') => {
    setAuthMode(mode);
    setAuthOpen(true);
  }, []);
  const closeAuth = useCallback(() => setAuthOpen(false), []);

  const login = useCallback(async (email: string, password: string) => {
    const account = await apiRequest<StudentUser>('/api/auth/login', { method: 'POST', json: { email, password } });
    setUser(account); setAuthOpen(false); return account;
  }, []);
  const register = useCallback(async (payload: { fullName: string; email: string; password: string; university: string; major: string }) => {
    const account = await apiRequest<StudentUser>('/api/auth/register', { method: 'POST', json: payload });
    setUser(account); setAuthOpen(false); return account;
  }, []);
  const updateProfile = useCallback(async (payload: Partial<StudentUser> & { fullName: string; newPassword?: string }) => {
    const account = await apiRequest<StudentUser>('/api/auth/profile', { method: 'PUT', json: payload });
    setUser(account); setAuthOpen(false); return account;
  }, []);
  const uploadPhoto = useCallback(async (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    const uploaded = await apiRequest<{ path: string }>('/api/files', { method: 'POST', body: formData });
    const account = await apiRequest<StudentUser>('/api/auth/photo', {
      method: 'PUT', json: { photoPath: uploaded.path },
    });
    setUser(account);
    return account;
  }, []);

  const logout = useCallback(async () => {
    await apiRequest('/api/auth/logout', { method: 'POST' });
    setUser(null); setAuthOpen(false);
  }, []);

  const value = useMemo(() => ({ user, authOpen, authMode, assistantOpen, loadingUser, openAuth, closeAuth, setAssistantOpen, login, register, updateProfile, uploadPhoto, logout }),
    [user, authOpen, authMode, assistantOpen, loadingUser, openAuth, closeAuth, login, register, updateProfile, uploadPhoto, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error('useAuth must be used inside AuthProvider');
  return value;
}
