import { useCallback, useEffect, useState } from 'react'
import { api } from '../services/api'

const fetchAll = () => Promise.all([api.listCards(), api.listDecks()])

// Carrega cartas e decks da API. reload() busca de novo depois de cadastrar, editar ou excluir.
export function useGrimorio() {
  const [data, setData] = useState({ cards: [], decks: [] })
  const [status, setStatus] = useState('loading')
  const [error, setError] = useState(null)

  const apply = useCallback(([cards, decks]) => {
    setData({ cards, decks })
    setError(null)
    setStatus('ready')
  }, [])

  const fail = useCallback((e) => {
    setError(e.message)
    setStatus('error')
  }, [])

  const reload = useCallback(() => fetchAll().then(apply, fail), [apply, fail])

  const retry = () => {
    setStatus('loading')
    reload()
  }

  useEffect(() => {
    let active = true
    fetchAll().then(
      (result) => active && apply(result),
      (e) => active && fail(e),
    )
    return () => {
      active = false
    }
  }, [apply, fail])

  return { cards: data.cards, decks: data.decks, status, error, reload, retry }
}
