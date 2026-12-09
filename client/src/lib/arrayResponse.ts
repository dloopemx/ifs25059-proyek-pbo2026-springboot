/**
 * Validate list-shaped API responses before storing them in React state.
 * The Team Finder endpoint returns a JSON array from the Spring Boot backend.
 */
export function requireArray<T>(value: unknown, endpoint: string): T[] {
  if (Array.isArray(value)) {
    return value as T[];
  }

  throw new Error(
    `Respons API ${endpoint} bukan berupa daftar (Array). Pastikan VITE_API_URL di Vercel mengarah ke backend Spring Boot yang benar.`
  );
}
