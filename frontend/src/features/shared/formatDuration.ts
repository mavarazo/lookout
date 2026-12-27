export function formatShortDuration(minutes: number): string {
  const normalizedHours = Math.floor(minutes / 60)
  const normalizedMinutes = minutes % 60

  const parts: string[] = []
  if (normalizedHours) parts.push(`${normalizedHours}h`)
  if (normalizedMinutes) parts.push(`${normalizedMinutes}min`)
  return parts.join(' ') || '0min'
}
