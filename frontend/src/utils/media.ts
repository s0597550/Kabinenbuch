/**
 * Hilfen für Video-Links im Frontend. Die verbindliche Prüfung macht das Backend;
 * hier geht es nur um schnelles Feedback beim Tippen.
 */

const YOUTUBE = /^(https?:\/\/)?((www|m)\.)?(youtube\.com\/(watch\?.*v=|shorts\/|embed\/|live\/)|youtu\.be\/)[A-Za-z0-9_-]{11}/i
const INSTAGRAM = /^(https?:\/\/)?(www\.)?instagram\.com\/([A-Za-z0-9_.]+\/)?(p|reel|reels|tv)\/[A-Za-z0-9_-]{5,}/i

export function looksLikeMediaLink(url: string): boolean {
  const value = url.trim()
  return YOUTUBE.test(value) || INSTAGRAM.test(value)
}

/**
 * Einbettungs-Adresse im datenschutzfreundlichen Modus (youtube-nocookie.com):
 * YouTube setzt dann erst beim Abspielen Cookies.
 */
export function youtubeEmbedUrl(videoId: string): string {
  return `https://www.youtube-nocookie.com/embed/${encodeURIComponent(videoId)}?rel=0`
}
