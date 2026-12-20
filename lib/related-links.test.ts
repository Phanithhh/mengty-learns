import fs from 'node:fs';
import path from 'node:path';
import matter from 'gray-matter';
import { describe, expect, it } from 'vitest';

// The docs page and the radar page both drop a `related` slug that has no page,
// so a typo or a renamed page would vanish from the UI without an error.
// This test makes that a failure instead.

const CONTENT = path.join(process.cwd(), 'content');
const DOCS = path.join(CONTENT, 'docs');

function mdxFiles(dir: string): string[] {
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap((entry) => {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) return mdxFiles(full);
    return entry.name.endsWith('.mdx') ? [full] : [];
  });
}

function docSlug(file: string): string {
  return path
    .relative(DOCS, file)
    .split(path.sep)
    .join('/')
    .replace(/\.mdx$/, '')
    .replace(/(^|\/)index$/, '');
}

const docSlugs = new Set(mdxFiles(DOCS).map(docSlug));

const filesWithRelated = [...mdxFiles(DOCS), ...mdxFiles(path.join(CONTENT, 'radar'))]
  .map((file) => ({
    file: path.relative(process.cwd(), file).split(path.sep).join('/'),
    related: (matter(fs.readFileSync(file, 'utf8')).data.related ?? []) as unknown[],
  }))
  .filter(({ related }) => related.length > 0);

describe('related links', () => {
  it('finds docs pages and pages that declare related links', () => {
    expect(docSlugs.size).toBeGreaterThan(100);
    expect(filesWithRelated.length).toBeGreaterThan(100);
  });

  it.each(filesWithRelated)('$file: every related slug is an existing docs page', ({ related }) => {
    const missing = related.filter((slug) => typeof slug !== 'string' || !docSlugs.has(slug));
    expect(missing).toEqual([]);
  });

  it.each(filesWithRelated)('$file: related slugs are not repeated', ({ related }) => {
    expect(new Set(related).size).toBe(related.length);
  });
});
