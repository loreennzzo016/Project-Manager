import { useAuthStore } from './stores/auth'

export const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'
export const wsBaseUrl = import.meta.env.VITE_WS_BASE_URL ?? 'http://localhost:8080'

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const auth = useAuthStore()
  const response = await fetch(`${apiBaseUrl}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(auth.accessToken ? { Authorization: `Bearer ${auth.accessToken}` } : {}),
      ...options.headers
    }
  })
  if (!response.ok) {
    throw new Error(await response.text())
  }
  return response.json() as Promise<T>
}

