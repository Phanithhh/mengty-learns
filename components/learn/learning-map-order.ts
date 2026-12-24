import fs from 'node:fs';
import path from 'node:path';

const DOCS_DIR = path.join(process.cwd(), 'content', 'docs');

const LEVEL_RANK: Record<string, number> = {
  beginner: 0,
  intermediate: 1,
  advanced: 2,
};

export interface LearningPageLike {
  slugs: string[];
  data: { level?: string; title: string };
}

export function readMetaOrder(dir: string): string[] {
  try {
    const meta = JSON.parse(fs.readFileSync(path.join(DOCS_DIR, dir, 'meta.json'), 'utf8'));
    return Array.isArray(meta.pages) ? meta.pages : [];
  } catch {
    return [];
  }
}

const SEPARATOR = /^---(?:\[[^\]]+\])?(.+)---$/;

/** True for a sidebar group label entry (`---Label---`) in meta.json. */
export function isSeparator(entry: string): boolean {
  return entry.startsWith('---');
}

/**
 * The sidebar group a page sits under: the label of the nearest `---Label---`
 * above it in its folder's meta.json, or null when the folder has no groups.
 */
export function metaGroup(slugs: string[]): string | null {
  if (slugs.length < 2) return null;
  const order = readMetaOrder(slugs.slice(0, -1).join('/'));
  let label: string | null = null;
  for (const entry of order) {
    const match = SEPARATOR.exec(entry);
    if (match) label = match[1].trim();
    else if (entry === slugs[slugs.length - 1]) return label;
  }
  return null;
}

/** Position of a page in the sidebar: its index in meta.json at every folder level. */
export function metaRank(slugs: string[]): number[] {
  const rank: number[] = [];
  for (let depth = 1; depth < slugs.length; depth++) {
    const i = readMetaOrder(slugs.slice(0, depth).join('/')).indexOf(slugs[depth]);
    rank.push(i === -1 ? Number.MAX_SAFE_INTEGER : i);
  }
  return rank;
}

export function compareRank(a: number[], b: number[]): number {
  for (let i = 0; i < Math.max(a.length, b.length); i++) {
    const d = (a[i] ?? -1) - (b[i] ?? -1);
    if (d !== 0) return d;
  }
  return 0;
}

/**
 * A section split into subfolders (e.g. english/g1, g2, g3) or into sidebar
 * groups (`---Label---`) is a curriculum: follow the sidebar order. A flat,
 * ungrouped section goes beginner -> advanced first.
 */
export function orderPages<T extends LearningPageLike>(all: T[]): T[] {
  const grouped = all.some((page) =>
    readMetaOrder(page.slugs.slice(0, -1).join('/')).some(isSeparator),
  );
  const nested = grouped || all.some((page) => page.slugs.length > 2);
  return all
    .map((page) => ({ page, rank: metaRank(page.slugs) }))
    .sort((a, b) => {
      if (!nested) {
        const la = LEVEL_RANK[a.page.data.level ?? 'intermediate'] ?? 1;
        const lb = LEVEL_RANK[b.page.data.level ?? 'intermediate'] ?? 1;
        if (la !== lb) return la - lb;
      }
      return compareRank(a.rank, b.rank) || a.page.data.title.localeCompare(b.page.data.title);
    })
    .map(({ page }) => page);
}
