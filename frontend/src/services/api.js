// Cliente da API REST (Spring Boot). Em desenvolvimento o Vite repassa /api para localhost:8080.
const BASE = (import.meta.env.VITE_API_URL ?? '/api').replace(/\/$/, '')

export class ApiError extends Error {
  constructor(message, status, errors = {}) {
    super(message)
    this.status = status
    this.errors = errors
  }
}

const OFFLINE = 'Não foi possível conectar à API. Verifique se o backend está rodando (porta 8080).'

async function request(path, { method = 'GET', body } = {}) {
  let res
  try {
    res = await fetch(`${BASE}${path}`, {
      method,
      headers: { Accept: 'application/json', ...(body ? { 'Content-Type': 'application/json' } : {}) },
      body: body ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiError(OFFLINE, 0)
  }
  if (res.status === 204) return null

  const data = await res.json().catch(() => null)
  if (!res.ok) {
    // Sem corpo JSON e status 5xx: em geral o proxy do Vite não achou o backend.
    const message = data?.detail ?? (res.status >= 500 ? OFFLINE : `Erro ${res.status}`)
    throw new ApiError(message, res.status, data?.errors)
  }
  return data
}

export const api = {
  listCards: () => request('/cards'),
  getCard: (id) => request(`/cards/${id}`),
  createCard: (card) => request('/cards', { method: 'POST', body: card }),
  updateCard: (id, card) => request(`/cards/${id}`, { method: 'PUT', body: card }),
  deleteCard: (id) => request(`/cards/${id}`, { method: 'DELETE' }),
  listDecks: () => request('/decks'),
}
