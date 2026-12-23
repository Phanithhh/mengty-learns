'use client';

import { Suspense, lazy } from 'react';
import type { LearningMapItem } from './LearningMapClient';
import { groupItems, summaryLabel } from './learning-map-groups';

const LazyLearningMapClient = lazy(() => import('./LearningMapClient'));

function LearningMapFallback({ items }: { items: LearningMapItem[] }) {
  const groups = groupItems(items);
  return (
    <div>
      <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
        <span className="text-footnote font-medium text-muted-foreground">
          {summaryLabel(items, groups)}
        </span>
      </div>
      <div className="space-y-4 rounded-panel bg-grouped p-3 sm:p-4">
        {groups.map((group) => (
          <div key={`${group.label ?? 'all'}-${group.start}`}>
            {group.label && (
              <h3 className="mb-2 flex items-baseline justify-between gap-2 px-1 font-sans text-footnote font-semibold uppercase tracking-wide text-muted-foreground">
                <span>{group.label}</span>
                <span className="shrink-0 whitespace-nowrap font-medium normal-case tracking-normal tabular-nums">
                  {group.items.length} {group.items.length === 1 ? 'page' : 'pages'}
                </span>
              </h3>
            )}
            <ol className="space-y-2.5" start={group.start + 1}>
              {group.items.map((item) => (
                <li
                  key={item.url}
                  className="flex min-h-tap items-center justify-between rounded-panel border border-border bg-card px-3.5 py-2.5"
                >
                  <span className="text-[15px] font-semibold text-foreground">{item.title}</span>
                </li>
              ))}
            </ol>
          </div>
        ))}
      </div>
    </div>
  );
}

export function LearningMapLazy({ items }: { items: LearningMapItem[] }) {
  return (
    <Suspense fallback={<LearningMapFallback items={items} />}>
      <LazyLearningMapClient items={items} />
    </Suspense>
  );
}
