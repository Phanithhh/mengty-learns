// Response headers for every route, applied by next.config.mjs headers().
// On Vercel those headers cover pages and static files alike.

/**
 * CSP, as strict as a statically pre-rendered Next.js app allows:
 * - script-src needs 'unsafe-inline': Next streams the RSC payload in inline
 *   <script> tags (self.__next_f.push) and the theme script is inline. Pages are
 *   pre-rendered at build time, so per-request nonces are impossible, and the
 *   inline payloads differ on every page, so hashes are impractical. No
 *   'unsafe-eval' and no third-party script origins.
 * - style-src needs 'unsafe-inline': React Flow, motion and Fumadocs set
 *   inline style attributes.
 * Everything else is same-origin only: no third-party scripts or endpoints.
 */

export const contentSecurityPolicy = [
  "default-src 'self'",
  "script-src 'self' 'unsafe-inline'",
  "style-src 'self' 'unsafe-inline'",
  "img-src 'self' data: blob:",
  "font-src 'self' data:",
  "connect-src 'self'",
  "worker-src 'self' blob:",
  "manifest-src 'self'",
  "object-src 'none'",
  "base-uri 'self'",
  "form-action 'self'",
  "frame-ancestors 'none'",
].join('; ');

/** @type {{ key: string, value: string }[]} */
export const securityHeaders = [
  { key: 'Content-Security-Policy', value: contentSecurityPolicy },
  // No `preload` until the owner decides (it is hard to undo).
  { key: 'Strict-Transport-Security', value: 'max-age=31536000; includeSubDomains' },
  { key: 'X-Content-Type-Options', value: 'nosniff' },
  { key: 'Referrer-Policy', value: 'strict-origin-when-cross-origin' },
  {
    key: 'Permissions-Policy',
    value: 'camera=(), microphone=(), geolocation=(), payment=(), usb=()',
  },
  // Legacy twin of frame-ancestors 'none' for old browsers.
  { key: 'X-Frame-Options', value: 'DENY' },
];

