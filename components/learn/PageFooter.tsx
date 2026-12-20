import Link from 'next/link';
import { ExternalLink } from 'lucide-react';

export interface RelatedLink {
  slug: string;
  title: string;
  url: string;
}

interface PageFooterProps {
  related?: RelatedLink[];
  sources?: { title: string; url: string }[];
}

export function PageFooter({ related, sources }: PageFooterProps) {
  return (
    <div className="mt-12 pt-8 border-t space-y-6">
      {related && related.length > 0 && (
        <nav aria-labelledby="related-notes-heading">
          <h2
            id="related-notes-heading"
            className="text-sm font-semibold mb-3 text-muted-foreground uppercase tracking-wider"
          >
            Related Notes
          </h2>
          <ul className="flex flex-wrap gap-2">
            {related.map((rel) => (
              <li key={rel.slug}>
                <Link
                  href={rel.url}
                  prefetch={false}
                  className="inline-flex min-h-8 items-center px-3 py-1.5 rounded-pill bg-secondary text-secondary-foreground text-subheadline hover:bg-primary hover:text-primary-foreground transition-colors"
                >
                  {rel.title}
                </Link>
              </li>
            ))}
          </ul>
        </nav>
      )}

      {sources && sources.length > 0 && (
        <div>
          <h2 className="text-sm font-semibold mb-3 text-muted-foreground uppercase tracking-wider">Sources</h2>
          <ul className="space-y-1.5 text-subheadline">
            {sources.map((src, i) => (
              <li key={i}>
                <a
                  href={src.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-primary hover:underline inline-flex items-center gap-1"
                >
                  {src.title}
                  <ExternalLink className="size-4 shrink-0" strokeWidth={1.75} aria-hidden="true" />
                  <span className="sr-only">(opens in a new tab)</span>
                </a>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
