// Cartas cadastradas sem imagem usam um verso genérico.
export const PLACEHOLDER = '/card-placeholder.svg'

export const cardImage = (card) => card.image || PLACEHOLDER
export const cardArt = (card) => card.art || card.image || PLACEHOLDER
