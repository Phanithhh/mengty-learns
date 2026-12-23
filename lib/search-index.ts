import type { StructuredData } from "fumadocs-core/mdx-plugins";
import type { AdvancedIndex } from "fumadocs-core/search/server";

/** Longest paragraph text kept per record: enough to match and to show a snippet. */
export const MAX_CONTENT_CHARS = 240;

/**
 * Common English words left out of the index. Search matches any query word
 * (threshold 1), so "the outbox" still finds "outbox"; dropping these words
 * shrinks the term-frequency table, which is most of the index.
 */
export const SEARCH_STOP_WORDS = [
  'a', 'about', 'after', 'all', 'also', 'an', 'and', 'any', 'are', 'as', 'at', 'be', 'because',
  'been', 'before', 'being', 'both', 'but', 'by', 'can', 'could', 'did', 'do', 'does', 'each',
  'for', 'from', 'had', 'has', 'have', 'he', 'her', 'here', 'his', 'how', 'i', 'if', 'in',
  'into', 'is', 'it', 'its', 'just', 'more', 'most', 'my', 'no', 'not', 'of', 'on', 'once',
  'one', 'only', 'or', 'other', 'our', 'out', 'over', 'same', 'she', 'should', 'so', 'some',
  'such', 'than', 'that', 'the', 'their', 'them', 'then', 'there', 'these', 'they', 'this',
  'those', 'through', 'to', 'too', 'under', 'until', 'up', 'very', 'was', 'we', 'were', 'what',
  'when', 'where', 'which', 'while', 'who', 'why', 'will', 'with', 'would', 'you', 'your',
];

/** Demo pages that exist to exercise components, not to be found by readers. */
const UNSEARCHABLE = /^\/docs\/kitchen-sink/;

interface SearchablePage {
  url: string;
  path: string;
  data: {
    title?: string;
    description?: string;
    structuredData?: unknown;
    load?: () => Promise<{ structuredData: unknown }>;
  };
}

const TABLE_DIVIDER = /\|(?:\s*:?-{3,}:?\s*\|)+/;

/**
 * Plain text for one search record. remark-structure stores a table row as raw
 * Markdown with the header and its `| --- |` divider repeated on every row;
 * keep only the row's own cells. Emphasis, code ticks and link targets are
 * dropped so they neither bloat the index nor show up in result snippets.
 */
export function plainSearchText(text: string): string {
  let out = text;
  const divider = TABLE_DIVIDER.exec(out);
  if (divider) {
    out = out
      .slice(divider.index + divider[0].length)
      .split('|')
      .map((cell) => cell.trim())
      .filter(Boolean)
      .join(' · ');
  }
  return out
    .replace(/!?\[([^\]]*)\]\([^)]*\)/g, '$1')
    .replace(/(\*\*|__|`)/g, '')
    .replace(/\s+/g, ' ')
    .trim();
}

/** Cut at a word boundary so a snippet never ends mid-word. */
export function trimContent(text: string, max = MAX_CONTENT_CHARS): string {
  const clean = text.replace(/\s+/g, " ").trim();
  if (clean.length <= max) return clean;
  const cut = clean.slice(0, max);
  const space = cut.lastIndexOf(" ");
  return `${(space > max * 0.6 ? cut.slice(0, space) : cut).trimEnd()}…`;
}

/** Longest text kept for one heading's section (all its paragraphs merged). */
export const MAX_SECTION_CHARS = 360;

/**
 * Keep the parts readers search for (every title, description and heading)
 * and one record per heading section: its paragraphs and table rows as plain
 * text, each trimmed, merged and capped. One record per section instead of
 * per paragraph removes most of the per-record ids, URLs and term tables,
 * which were the bulk of the index. Duplicate text in a section is kept once.
 */
export function slimStructuredData(data: StructuredData): StructuredData {
  const sections = new Map<string, { heading: string | undefined; parts: string[] }>();
  for (const item of data.contents) {
    const part = trimContent(plainSearchText(item.content));
    if (!part) continue;
    const key = item.heading ?? "";
    let section = sections.get(key);
    if (!section) {
      section = { heading: item.heading, parts: [] };
      sections.set(key, section);
    }
    if (!section.parts.includes(part)) section.parts.push(part);
  }
  const contents: StructuredData["contents"] = [];
  for (const { heading, parts } of sections.values()) {
    contents.push({ heading, content: trimContent(parts.join(" "), MAX_SECTION_CHARS) });
  }
  return { headings: data.headings, contents };
}

async function readStructuredData(
  page: SearchablePage,
): Promise<StructuredData> {
  const raw = page.data.structuredData;
  const value =
    typeof raw === "function"
      ? await (raw as (props: Record<string, unknown>) => unknown)({})
      : (raw ??
        (page.data.load ? (await page.data.load()).structuredData : undefined));
  if (!value || typeof value !== "object" || !("contents" in value)) {
    throw new Error(`No structured data for search on ${page.url}`);
  }
  return value as StructuredData;
}

export async function buildSearchIndex(
  page: SearchablePage,
): Promise<AdvancedIndex> {
  const structuredData = UNSEARCHABLE.test(page.url)
    ? { headings: [], contents: [] }
    : slimStructuredData(await readStructuredData(page));
  return {
    id: page.url,
    url: page.url,
    title: page.data.title ?? page.path,
    description: page.data.description,
    structuredData,
  };
}
