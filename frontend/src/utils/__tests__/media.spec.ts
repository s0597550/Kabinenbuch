import { describe, expect, it } from 'vitest'
import { looksLikeMediaLink, youtubeEmbedUrl } from '../media'

describe('media', () => {
  it.each([
    'https://www.youtube.com/watch?v=dQw4w9WgXcQ',
    'https://youtu.be/dQw4w9WgXcQ',
    'youtube.com/shorts/dQw4w9WgXcQ',
    'https://www.instagram.com/reel/C1a2B3c4D5e/',
    'https://www.instagram.com/hb_.coach/reel/C1a2B3c4D5e/',
  ])('erkennt %s', (url) => {
    expect(looksLikeMediaLink(url)).toBe(true)
  })

  it.each([
    'https://example.com/video',
    'https://www.youtube.com/@kanal',
    'https://www.instagram.com/hb_.coach/',
  ])('lehnt %s ab', (url) => {
    expect(looksLikeMediaLink(url)).toBe(false)
  })

  it('bettet im datenschutzfreundlichen Modus ein', () => {
    expect(youtubeEmbedUrl('dQw4w9WgXcQ')).toBe('https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ?rel=0')
  })
})
