import type { XYPosition } from "@xyflow/react";
import type { ClientFlowGraph } from "./graph";

/** Reader-dragged node positions, valid only for the layout they were made on. */
export interface NodeOverrides {
  layoutId: string;
  positions: Record<string, XYPosition>;
}

export interface Rect {
  x: number;
  y: number;
  width: number;
  height: number;
}

/** One key per computed layout: variant, direction and size bucket. */
export function layoutIdentity(
  flowKey: string,
  direction: string,
  bounds: { width: number; height: number },
): string {
  return `${flowKey}|${direction}|${Math.round(bounds.width)}x${Math.round(bounds.height)}`;
}

/** Keep a node of size width × height fully inside rect (top-left position). */
export function clampToRect(
  position: XYPosition,
  width: number,
  height: number,
  rect: Rect,
): XYPosition {
  const maxX = rect.x + Math.max(0, rect.width - width);
  const maxY = rect.y + Math.max(0, rect.height - height);
  return {
    x: Math.min(Math.max(position.x, rect.x), maxX),
    y: Math.min(Math.max(position.y, rect.y), maxY),
  };
}

/**
 * Apply dragged positions to a computed graph. Diagram nodes become draggable
 * (groups never are). Edges touching a moved node are flagged `moved`, so the
 * edge drops its precomputed skip lane and label box and routes from the live
 * handle positions instead.
 */
export function applyNodeOverrides(
  graph: ClientFlowGraph,
  positions: Record<string, XYPosition> | null,
  draggable: boolean,
): Pick<ClientFlowGraph, "nodes" | "edges"> {
  const moved = positions ?? {};
  const nodes = graph.nodes.map((node) => {
    if (node.type !== "ios") return node;
    const position = moved[node.id];
    return { ...node, draggable, position: position ?? node.position };
  });
  const edges = graph.edges.map((edge) => {
    if (!moved[edge.source] && !moved[edge.target]) return edge;
    return {
      ...edge,
      data: edge.data ? { ...edge.data, moved: true } : edge.data,
    };
  });
  return { nodes, edges };
}
