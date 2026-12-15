/** Größe des gespeicherten Profilbilds in Pixeln (quadratisch). */
export const AVATAR_SIZE = 256
/** Erlaubte Dateien bis zu dieser Größe – verkleinert wird danach im Browser. */
export const MAX_UPLOAD_BYTES = 15 * 1024 * 1024

export const ACCEPTED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp']

/** Prüft eine gewählte Datei und liefert eine Fehlermeldung oder null. */
export function checkImageFile(file: File): string | null {
  if (!ACCEPTED_IMAGE_TYPES.includes(file.type)) return 'Bitte ein JPG-, PNG- oder WebP-Bild wählen.'
  if (file.size > MAX_UPLOAD_BYTES) return 'Das Bild ist zu groß (höchstens 15 MB).'
  return null
}

/** Quadratischen Ausschnitt aus der Bildmitte berechnen. */
export function centerSquare(width: number, height: number): { sx: number; sy: number; size: number } {
  const size = Math.min(width, height)
  return { sx: Math.round((width - size) / 2), sy: Math.round((height - size) / 2), size }
}

/**
 * Schneidet das Bild quadratisch zu und verkleinert es auf 256 × 256 Pixel (JPEG).
 * So bleibt das Profilbild klein (meist unter 40 KB), egal wie groß das Foto vom Handy ist.
 */
export async function resizeToAvatar(file: File): Promise<Blob> {
  const bitmap = await createImageBitmap(file)
  const { sx, sy, size } = centerSquare(bitmap.width, bitmap.height)
  const canvas = document.createElement('canvas')
  canvas.width = AVATAR_SIZE
  canvas.height = AVATAR_SIZE
  const ctx = canvas.getContext('2d')
  if (!ctx) throw new Error('Bild konnte nicht verarbeitet werden.')
  ctx.fillStyle = '#ffffff'
  ctx.fillRect(0, 0, AVATAR_SIZE, AVATAR_SIZE)
  ctx.drawImage(bitmap, sx, sy, size, size, 0, 0, AVATAR_SIZE, AVATAR_SIZE)
  bitmap.close?.()
  return new Promise((resolve, reject) => {
    canvas.toBlob((blob) => (blob ? resolve(blob) : reject(new Error('Bild konnte nicht verarbeitet werden.'))), 'image/jpeg', 0.85)
  })
}
