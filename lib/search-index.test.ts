import { describe, expect, it } from 'vitest';
import { MAX_CONTENT_CHARS, MAX_SECTION_CHARS, plainSearchText, slimStructuredData, trimContent } from './search-index';

describe('search index slimming', () => {
  it('keeps only a table row’s own cells', () => {
    const row =
      '| Choice | What the ATM does | Risk | | ------ | ----------- | ---- | | **CP**: stay consistent | Refuse: "Service unavailable" | Angry customers |';
    expect(plainSearchText(row)).toBe('CP: stay consistent · Refuse: "Service unavailable" · Angry customers');
  });

  it('drops emphasis, code ticks and link targets', () => {
    expect(plainSearchText('Use **`SELECT ... FOR UPDATE`**, see [the docs](https://x.test/a).')).toBe(
      'Use SELECT ... FOR UPDATE, see the docs.',
    );
  });

  it('trims long text at a word boundary', () => {
    const long = 'word '.repeat(100);
    const out = trimContent(long);
    expect(out.length).toBeLessThanOrEqual(MAX_CONTENT_CHARS + 1);
    expect(out.endsWith('word…')).toBe(true);
    expect(trimContent('short text')).toBe('short text');
  });

  it('keeps every heading and merges each section into one record', () => {
    const slim = slimStructuredData({
      headings: [{ id: 'a', content: 'A' }],
      contents: [
        { heading: 'a', content: 'First **point**.' },
        { heading: 'b', content: 'Other section.' },
        { heading: 'a', content: 'First point.' },
        { heading: 'a', content: 'Second point.' },
        { heading: 'a', content: '   ' },
      ],
    });
    expect(slim.headings).toEqual([{ id: 'a', content: 'A' }]);
    expect(slim.contents).toEqual([
      { heading: 'a', content: 'First point. Second point.' },
      { heading: 'b', content: 'Other section.' },
    ]);
  });

  it('caps a merged section', () => {
    const contents = Array.from({ length: 20 }, (_, i) => ({ heading: 'a', content: `Paragraph ${i} ${'text '.repeat(20)}` }));
    const [section] = slimStructuredData({ headings: [], contents }).contents;
    expect(section.content.length).toBeLessThanOrEqual(MAX_SECTION_CHARS + 1);
  });
});
