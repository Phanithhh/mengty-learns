'use client';

import type { Node, NodeProps } from '@xyflow/react';

export interface GroupNodeData extends Record<string, unknown> {
  label: string;
  width: number;
  height: number;
}

export type FlowGroupNode = Node<GroupNodeData, 'group'>;

/**
 * Group label drawn above the edge layer (in a ViewportPortal) so an edge that
 * enters the group runs behind the label instead of striking through it (§5.5).
 * The label background is the group's own fill: material-thin over the canvas.
 */
export function GroupLabel({
  label,
  x,
  y,
  width,
}: {
  label: string;
  x: number;
  y: number;
  width: number;
}) {
  return (
    <div
      className="pointer-events-none absolute left-0 top-0 px-4 pt-3"
      // Above every edge layer (edges use z-index up to 20, elevated ones more).
      style={{ transform: `translate(${x + 1}px, ${y + 1}px)`, width: width - 2, zIndex: 1500 }}
    >
      <span
        className="whitespace-normal text-[11px] font-semibold uppercase leading-[15px] tracking-wider text-muted-foreground [box-decoration-break:clone]"
        style={{ backgroundColor: 'color-mix(in oklab, var(--background) 60%, var(--grouped))' }}
      >
        {label}
      </span>
    </div>
  );
}

/**
 * Frosted material-thin group container for architectural boundaries (hexagon, rings, layers).
 */
export function GroupNode({ data }: NodeProps<FlowGroupNode>) {
  return (
    <div
      style={{ width: data.width, height: data.height }}
      className="pointer-events-none rounded-panel border border-border material-thin px-4 pt-3"
    >
      {/* The visible label is drawn by GroupLabels above the edge layer (§5.5);
          this copy only keeps the frame's own text flow for print/no-portal. */}
      <span
        aria-hidden="true"
        className="invisible block whitespace-normal text-[11px] font-semibold uppercase leading-[15px] tracking-wider"
      >
        {data.label}
      </span>
    </div>
  );
}
