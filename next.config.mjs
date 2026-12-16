import { createMDX } from 'fumadocs-mdx/next';
import { securityHeaders } from './lib/security-headers.mjs';

const withMDX = createMDX();

/** @type {import('next').NextConfig} */
const config = {
  // Deployed on Vercel from a plain `next build`. Every route is still
  // pre-rendered at build time (scripts/check-static-routes.mjs enforces it).
  images: { unoptimized: true },
  trailingSlash: true,
  reactStrictMode: true,
  poweredByHeader: false,
  // Security headers on every response. On Vercel, next.config headers also
  // apply to static files, so this is the only place they are defined.
  async headers() {
    return [
      { source: '/:path*', headers: securityHeaders },
      {
        source: '/sw.js',
        headers: [
          { key: 'Cache-Control', value: 'no-cache' },
          { key: 'Service-Worker-Allowed', value: '/' },
        ],
      },
      {
        source: '/sw-manifest.json',
        headers: [{ key: 'Cache-Control', value: 'no-cache' }],
      },
    ];
  },
};

export default withMDX(config);
