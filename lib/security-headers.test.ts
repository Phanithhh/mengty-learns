import { describe, expect, it } from 'vitest';
import nextConfig from '../next.config.mjs';
import { contentSecurityPolicy, securityHeaders } from './security-headers.mjs';

describe('next.config headers', () => {
  it('sends exactly the security headers from lib/security-headers.mjs on every path', async () => {
    const rules = await nextConfig.headers!();
    expect(rules.find((r) => r.source === '/:path*')!.headers).toEqual(securityHeaders);
  });

  it('serves sw.js and sw-manifest.json with Cache-Control: no-cache', async () => {
    const rules = await nextConfig.headers!();
    const sw = Object.fromEntries(rules.find((r) => r.source === '/sw.js')!.headers.map((h) => [h.key, h.value]));
    expect(sw).toEqual({ 'Cache-Control': 'no-cache', 'Service-Worker-Allowed': '/' });
    expect(rules.find((r) => r.source === '/sw-manifest.json')!.headers).toEqual([
      { key: 'Cache-Control', value: 'no-cache' },
    ]);
  });
});

describe('content security policy', () => {
  const directives = Object.fromEntries(
    contentSecurityPolicy.split(';').map((d) => {
      const [name, ...values] = d.trim().split(/\s+/);
      return [name, values];
    })
  );

  it('blocks framing, plugins and base/form hijacking', () => {
    expect(directives['frame-ancestors']).toEqual(["'none'"]);
    expect(directives['object-src']).toEqual(["'none'"]);
    expect(directives['base-uri']).toEqual(["'self'"]);
    expect(directives['form-action']).toEqual(["'self'"]);
  });

  it('allows no eval and no third-party script origins', () => {
    expect(directives['script-src']).toEqual(["'self'", "'unsafe-inline'"]);
  });

  it('connects only to the same origin', () => {
    expect(directives['connect-src']).toEqual(["'self'"]);
  });

  it('sets HSTS for a year without preload', () => {
    const hsts = securityHeaders.find((h) => h.key === 'Strict-Transport-Security')!.value;
    expect(hsts).toBe('max-age=31536000; includeSubDomains');
  });
});
