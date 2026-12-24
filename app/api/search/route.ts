import { source } from "@/lib/source";
import { createFromSource } from "fumadocs-core/search/server";
import { SEARCH_STOP_WORDS, buildSearchIndex } from "@/lib/search-index";

export const revalidate = false;

// The static index is one JSON file the browser downloads on first search, and
// Vercel rejects a prerendered body over 20 MB. buildSearchIndex keeps every
// title, description and heading but trims long paragraphs; sorting is off
// because results are ranked by relevance (its index alone was ~7 MB), and
// common words are not indexed (see SEARCH_STOP_WORDS).
export const { staticGET: GET } = createFromSource(source, {
  // https://docs.orama.com/docs/orama-js/supported-languages
  language: "english",
  sort: { enabled: false },
  tokenizer: { language: "english", stopWords: SEARCH_STOP_WORDS },
  buildIndex: buildSearchIndex,
});
