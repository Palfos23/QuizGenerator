// Colours for players who haven't got one of their own (pass-and-play). Handed out by name in alphabetical order
// among the players in the game, so everyone in a game gets a different colour, and the same group of players looks
// the same in the turn chips, the score squares and the final result.
export const PLAYER_COLORS = ['#d9a066', '#3ddc97', '#8b7cff', '#ff6b8b', '#4fc3f7', '#f2c14e', '#c77dff', '#5fd3b0']

export function colorsFor(names) {
  const sorted = [...new Set(names.map(n => String(n ?? '')))].sort((a, b) => a.localeCompare(b))
  const map = {}
  sorted.forEach((n, i) => { map[n] = PLAYER_COLORS[i % PLAYER_COLORS.length] })
  return map
}
