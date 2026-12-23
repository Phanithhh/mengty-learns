import { source } from '@/lib/source';
import { LearningMapLazy } from './LearningMapLazy';
import type { LearningMapItem } from './LearningMapClient';
import { metaGroup, orderPages } from './learning-map-order';

/**
 * Server component that builds the ordered path for a section (sidebar groups
 * when the section has them, otherwise beginner -> advanced) and delegates
 * completion state to LearningMapClient.
 */
export function LearningMap({ section }: { section: string }) {
  const pages = orderPages(
    source.getPages().filter((page) => page.slugs[0] === section && page.slugs.length > 1),
  );

  const items: LearningMapItem[] = pages.map((page) => ({
    url: page.url,
    title: page.data.title,
    level: page.data.level ?? 'intermediate',
    kind: page.data.kind ?? 'note',
    group: metaGroup(page.slugs),
  }));

  return (
    <section aria-label={`${section} learning map`} className="not-prose my-6 rounded-card border border-border bg-card p-5">
      <h2 className="mb-1 font-sans text-title-3 font-semibold text-foreground">Learning map</h2>
      {items.length === 0 ? (
        <div className="mt-3 rounded-panel border border-dashed border-border bg-grouped p-5 text-subheadline text-muted-foreground">
          Lessons for this section are coming soon. Once published, they will appear here in beginner-to-advanced order.
        </div>
      ) : (
        <LearningMapLazy items={items} />
      )}
    </section>
  );
}
