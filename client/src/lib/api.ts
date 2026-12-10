export type ApiOptions = RequestInit & { json?: unknown };

// Keep every API call (including the CSRF bootstrap request) on the same
// backend origin. This prevents the AI matcher from sending a token obtained
// from the frontend origin to a separately configured API origin.
const API_BASE_URL = (import.meta.env.VITE_API_URL || '').replace(/\/$/, '');
let csrfTokenCache = '';

function apiUrl(path: string): string {
  if (/^https?:\/\//i.test(path)) return path;
  return `${API_BASE_URL}${path.startsWith('/') ? path : `/${path}`}`;
}

async function refreshCsrfCookie() {
  const response = await fetch(apiUrl('/api/auth/csrf'), { credentials: 'include' });
  if (!response.ok) throw new Error(`Tidak dapat menyiapkan token keamanan (${response.status}).`);
  const data = await response.json();
  csrfTokenCache = typeof data?.token === 'string' ? data.token : '';
}

export async function apiRequest<T = any>(path: string, options: ApiOptions = {}): Promise<T> {
  const method = (options.method || 'GET').toUpperCase();
  const headers = new Headers(options.headers || {});
  let body = options.body;
  if (options.json !== undefined) {
    headers.set('Content-Type', 'application/json');
    body = JSON.stringify(options.json);
  }

  // /match is intentionally CSRF-exempt server-side because it is a public,
  // read-only recommendation calculation. All state-changing calls remain protected.
  const isReadOnlyMatcher = path.replace(API_BASE_URL, '').split('?')[0] === '/api/recommendations/match';
  if (!['GET', 'HEAD', 'OPTIONS'].includes(method) && !isReadOnlyMatcher) {
    await refreshCsrfCookie();
    if (csrfTokenCache) headers.set('X-XSRF-TOKEN', csrfTokenCache);
  }

  const response = await fetch(apiUrl(path), {
    ...options, method, headers, body, credentials: 'include'
  });
  const raw = await response.text();
  let data: any = null;
  if (raw) {
    const contentType = response.headers.get('content-type') || '';
    const trimmedBody = raw.trimStart().toLowerCase();
    const isHtml =
      contentType.toLowerCase().includes('text/html') ||
      trimmedBody.startsWith('<!doctype html') ||
      trimmedBody.startsWith('<html');

    if (isHtml) {
      throw new Error(
        'Endpoint API mengembalikan HTML, bukan JSON. Periksa VITE_API_URL pada Environment Variables Vercel dan pastikan URL tersebut mengarah ke backend Spring Boot.'
      );
    }

    try { data = JSON.parse(raw); } catch { data = { message: raw }; }
  }
  if (!response.ok) {
    const error = new Error(data?.message || `Permintaan gagal (${response.status}).`);
    (error as any).status = response.status;
    throw error;
  }
  return data as T;
}
