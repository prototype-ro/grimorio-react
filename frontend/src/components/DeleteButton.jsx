import { useState } from 'react'

// Exclusão em dois cliques: o primeiro pede confirmação, o segundo chama a API.
export default function DeleteButton({ name, onDelete }) {
  const [confirming, setConfirming] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)

  if (!confirming) {
    return (
      <button type="button" className="btn ghost danger" onClick={() => setConfirming(true)}>
        Excluir
      </button>
    )
  }

  const confirm = async () => {
    setBusy(true)
    setError(null)
    try {
      await onDelete()
    } catch (e) {
      setError(e.message)
      setBusy(false)
    }
  }

  return (
    <span className="confirm" role="group" aria-label={`Confirmar exclusão de ${name}`}>
      <button type="button" className="btn danger" onClick={confirm} disabled={busy} autoFocus>
        {busy ? 'Excluindo…' : 'Confirmar exclusão'}
      </button>
      <button type="button" className="btn ghost" onClick={() => setConfirming(false)} disabled={busy}>
        Cancelar
      </button>
      {error && <span className="field-error" role="alert">{error}</span>}
    </span>
  )
}
