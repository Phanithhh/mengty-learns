import fs from 'node:fs';
import { describe, expect, it } from 'vitest';
import { compareRank, metaRank, orderPages, type LearningPageLike } from './learning-map-order';

interface TestPage extends LearningPageLike {
  url: string;
}

function page(slugs: string[], level: LearningPageLike['data']['level']): TestPage {
  return {
    slugs,
    url: `/docs/${slugs.join('/')}/`,
    data: { title: slugs[slugs.length - 1], level },
  };
}

function metaPages(dir: string): string[] {
  return JSON.parse(fs.readFileSync(`content/docs/${dir}/meta.json`, 'utf8')).pages;
}

describe('learning map ordering', () => {
  it('ranks a page by its index in meta.json at every folder level', () => {
    expect(metaRank(['english', 'g1', 'word-order'])).toEqual([3, 0]);
    expect(metaRank(['english', 'g3', 'tense-review'])).toEqual([5, 11]);
  });

  it('compares rank vectors lexicographically and sorts unlisted pages last', () => {
    expect(compareRank([3, 0], [3, 1])).toBeLessThan(0);
    expect(compareRank([3, 0], [4, 0])).toBeLessThan(0);
    expect(compareRank([Number.MAX_SAFE_INTEGER], [0])).toBeGreaterThan(0);
  });

  it('orders a section with subfolders by the sidebar order, not by level', () => {
    const groups = ['g1', 'g2', 'g3'];
    const pages: TestPage[] = [];
    for (const group of groups) {
      for (const slug of metaPages(`english/${group}`)) {
        // Deliberately invert the levels: sidebar order must still win.
        pages.push(page(['english', group, slug], group === 'g3' ? 'beginner' : 'advanced'));
      }
    }
    pages.push(page(['english', 'top-20-mistakes'], 'advanced'));
    pages.push(page(['english', 'placement-check'], 'advanced'));

    const ordered = orderPages([...pages].reverse()).map((p) => p.slugs.join('/'));

    expect(ordered).toEqual([
      'english/placement-check',
      'english/top-20-mistakes',
      ...groups.flatMap((group) =>
        metaPages(`english/${group}`).map((slug) => `english/${group}/${slug}`),
      ),
    ]);
  });

  it('keeps a flat section in beginner -> advanced order', () => {
    const pages = [
      page(['no-such-section', 'advanced-note'], 'advanced'),
      page(['no-such-section', 'beginner-note'], 'beginner'),
      page(['no-such-section', 'intermediate-note'], 'intermediate'),
    ];

    expect(orderPages(pages).map((p) => p.slugs[1])).toEqual([
      'beginner-note',
      'intermediate-note',
      'advanced-note',
    ]);
  });
});
