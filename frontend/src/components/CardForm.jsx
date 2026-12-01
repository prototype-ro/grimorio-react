import { useEffect, useState } from 'react'
import { COLOR_INFO } from '../utils/colors'
import { RARITY } from '../utils/format'
import { cardImage } from '../utils/images'

const COLORS = ['W', 'U', 'B', 'R', 'G']

const EMPTY = {
  name: '', manaCost: '', typeLine: '', colors: [], power: '', toughness: '',
  rarity: 'common', set: 'Grimório', oracleText: '', image: '', art: '',
}

// Converte a carta da API para os valores do formulário (null vira campo vazio).
function toForm(card) {
  if (!card) return EMPTY
  return {
    name: card.name,
    manaCost: card.manaCost ?? '',
    typeLine: card.typeLine,
    colors: card.colors ?? [],
    power: card.power ?? '',
    toughness: card.toughness ?? '',
    rarity: card.rarity,
    set: card.set ?? '',
    oracleText: card.oracleText ?? '',
    image: card.image ?? '',
    art: card.art && card.art !== card.image ? card.art : '',
  }
}

const toNumber = (v) => (v === '' ? null : Number(v))

// Cadastro (card = null) e edição. Custo convertido, tipos e identidade de cor são calculados pela API.
export default function CardForm({ card, onSave, onClose }) {
  const [values, setValues] = useState(() => toForm(card))
  const [errors, setErrors] = useState({})
  const [message, setMessage] = useState(null)
  const [saving, setSaving] = useState(false)
  const editing = Boolean(card)

  useEffect(() => {
    const onKey = (e) => e.key === 'Escape' && onClose()
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [onClose])

  // Ao mexer num campo, some o erro que a API devolveu para ele.
  const clearError = (key) => setErrors((prev) => (prev[key] ? { ...prev, [key]: undefined } : prev))
  const set = (key) => (e) => {
    setValues((v) => ({ ...v, [key]: e.target.value }))
    clearError(key)
  }
  const toggleColor = (c) => {
    setValues((v) => ({ ...v, colors: v.colors.includes(c) ? v.colors.filter((x) => x !== c) : [...v.colors, c] }))
    clearError('colors')
  }

  const submit = async (e) => {
    e.preventDefault()
    setSaving(true)
    setErrors({})
    setMessage(null)
    try {
      // Parte da carta original para não perder campos fora do formulário (rank EDHREC, link Scryfall).
      await onSave({ ...(card ?? {}), ...values, power: toNumber(values.power), toughness: toNumber(values.toughness) })
    } catch (err) {
      setErrors(err.errors ?? {})
      setMessage(err.message)
      setSaving(false)
    }
  }

  const field = (key, label, input, hint) => (
    <label className={`field ${errors[key] ? 'invalid' : ''}`}>
      <span>{label}</span>
      {input}
      {errors[key] ? <small className="field-error">{errors[key]}</small> : hint && <small>{hint}</small>}
    </label>
  )

  const attrs = (key) => ({ value: values[key], onChange: set(key), 'aria-invalid': Boolean(errors[key]) })

  return (
    <div className="overlay">
      <form className="modal form-modal" role="dialog" aria-modal="true" aria-label={editing ? `Editar ${card.name}` : 'Nova carta'} onSubmit={submit} noValidate>
        <button type="button" className="close" onClick={onClose} aria-label="Fechar">×</button>

        <div className="form-preview">
          <img src={cardImage(values)} alt="" />
          {editing && <span className="card-id">#{String(card.id).padStart(3, '0')}</span>}
        </div>

        <div className="form-fields">
          <h2>{editing ? 'Editar carta' : 'Nova carta'}</h2>

          {field('name', 'Nome *', <input {...attrs('name')} required maxLength={150} autoFocus />)}
          <div className="field-row">
            {field('manaCost', 'Custo de mana', <input {...attrs('manaCost')} placeholder="{2}{U}{U}" />, 'Formato {2}{U}{U}')}
            {field('rarity', 'Raridade *', (
              <select {...attrs('rarity')}>
                {Object.entries(RARITY).map(([k, label]) => <option key={k} value={k}>{label}</option>)}
              </select>
            ))}
          </div>
          {field('typeLine', 'Linha de tipo *', <input {...attrs('typeLine')} required placeholder="Creature — Elf Druid" />)}

          <fieldset className={`field ${errors.colors ? 'invalid' : ''}`}>
            <legend>Cores</legend>
            <div className="color-picks">
              {COLORS.map((c) => (
                <button
                  key={c}
                  type="button"
                  className={`chip ${values.colors.includes(c) ? 'active' : ''}`}
                  style={{ '--tone': COLOR_INFO[c].css }}
                  aria-pressed={values.colors.includes(c)}
                  onClick={() => toggleColor(c)}
                >
                  {COLOR_INFO[c].label}
                </button>
              ))}
            </div>
            {errors.colors ? <small className="field-error">{errors.colors}</small> : <small>Nenhuma marcada = incolor</small>}
          </fieldset>

          <div className="field-row">
            {field('power', 'Poder', <input {...attrs('power')} type="number" min="0" max="99" inputMode="numeric" />)}
            {field('toughness', 'Resistência', <input {...attrs('toughness')} type="number" min="0" max="99" inputMode="numeric" />)}
            {field('set', 'Coleção', <input {...attrs('set')} maxLength={100} />)}
          </div>
          {field('oracleText', 'Texto da carta', <textarea {...attrs('oracleText')} rows={3} maxLength={2000} />)}
          {field('image', 'URL da imagem', <input {...attrs('image')} type="url" placeholder="https://…" />)}
          {field('art', 'URL da arte (recorte)', <input {...attrs('art')} type="url" placeholder="https://…" />, 'Vazio = usa a imagem')}

          {message && <p className="form-error" role="alert">{message}</p>}
          <div className="modal-actions">
            <button type="submit" className="btn" disabled={saving}>{saving ? 'Salvando…' : editing ? 'Salvar alterações' : 'Cadastrar carta'}</button>
            <button type="button" className="btn ghost" onClick={onClose}>Cancelar</button>
          </div>
        </div>
      </form>
    </div>
  )
}
