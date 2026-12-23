export interface GroupableItem {
  group?: string | null;
}

export interface ItemGroup<T> {
  /** Sidebar group label, or null for an ungrouped section. */
  label: string | null;
  /** Index of the group's first item in the whole list (for continuous numbering). */
  start: number;
  items: T[];
}

/** Split an ordered list into runs of consecutive items that share a group label. */
export function groupItems<T extends GroupableItem>(items: T[]): ItemGroup<T>[] {
  const groups: ItemGroup<T>[] = [];
  items.forEach((item, index) => {
    const label = item.group ?? null;
    const last = groups[groups.length - 1];
    if (last && last.label === label) last.items.push(item);
    else groups.push({ label, start: index, items: [item] });
  });
  return groups;
}

/** "38 pages · 7 groups" for a grouped section, "12 pages · beginner to advanced" otherwise. */
export function summaryLabel(items: GroupableItem[], groups: ItemGroup<unknown>[]): string {
  const pages = `${items.length} ${items.length === 1 ? 'page' : 'pages'}`;
  const named = groups.filter((group) => group.label !== null).length;
  return named > 0 ? `${pages} · ${named} ${named === 1 ? 'group' : 'groups'}` : `${pages} · beginner to advanced`;
}
