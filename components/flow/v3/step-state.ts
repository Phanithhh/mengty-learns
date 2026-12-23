import type { ParsedFlowStep } from "../types";
import type { ClientFlowGraph } from "./graph";

/** Path names in order of first appearance; empty when the flow has one route. */
export function listPaths(steps: Pick<ParsedFlowStep, "path">[]): string[] {
  const out: string[] = [];
  for (const step of steps) {
    if (step.path && !out.includes(step.path)) out.push(step.path);
  }
  return out;
}

/**
 * Indices (into the full step list) of the steps a reader walks on one path:
 * the shared steps (no path) plus that path's own steps, in authored order.
 * With no paths, every step.
 */
export function pathStepIndices(
  steps: Pick<ParsedFlowStep, "path">[],
  path: string | null,
): number[] {
  const out: number[] = [];
  steps.forEach((step, idx) => {
    if (!step.path || step.path === path) out.push(idx);
  });
  return out;
}

function endpoints(edge: string): [string, string] {
  const [from = "", to = ""] = edge.split("->").map((part) => part.trim());
  return [from, to];
}

/**
 * Applies the reader's position to a computed graph, for both the precomputed
 * and the client-fallback layouts:
 * - `onPath`: original indices of the steps on the chosen path (in order);
 * - `position`: the reader's index within `onPath` (-1 = overview).
 *
 * The active edge shows the path-local step number; visited means earlier on
 * this path; edges and nodes used only by another path are marked off-path
 * (drawn quieter, §4.4 / §5.6). Nodes not in the active step are dimmed by
 * IosNode itself; text is never dimmed.
 */
export function applyStepState(
  graph: ClientFlowGraph,
  steps: ParsedFlowStep[],
  onPath: number[],
  position: number,
): ClientFlowGraph {
  const rank = new Map(onPath.map((idx, i) => [idx, i]));
  const activeIdx = position >= 0 ? onPath[position] : undefined;
  const activeStep = activeIdx !== undefined ? steps[activeIdx] : undefined;
  const activeNodes = new Set(activeStep ? endpoints(activeStep.edge) : []);
  const hasPaths = onPath.length < steps.length;

  const buckets = new Map<string, number[]>();
  const nodeOnPath = new Map<string, boolean>();
  steps.forEach((step, idx) => {
    const [from, to] = endpoints(step.edge);
    const key = `${from}->${to}:${step.kind ?? "request"}`;
    buckets.set(key, [...(buckets.get(key) ?? []), idx]);
    const used = rank.has(idx);
    for (const id of [from, to])
      nodeOnPath.set(id, (nodeOnPath.get(id) ?? false) || used);
  });

  const edges = graph.edges.map((edge) => {
    const idxs = buckets.get(edge.id) ?? [];
    const isActive = activeIdx !== undefined && idxs.includes(activeIdx);
    const isVisited =
      !isActive &&
      position >= 0 &&
      idxs.some((idx) => (rank.get(idx) ?? Infinity) < position);
    const offPath = hasPaths && !idxs.some((idx) => rank.has(idx));
    return {
      ...edge,
      zIndex: isActive ? 20 : isVisited ? 10 : 0,
      data: edge.data
        ? {
            ...edge.data,
            isActive,
            isVisited,
            offPath,
            isOverview: position < 0,
            activeStepNumber: isActive ? position + 1 : null,
          }
        : edge.data,
    };
  });

  const nodes = graph.nodes.map((node) => {
    if (node.type !== "ios") return node;
    return {
      ...node,
      data: {
        ...node.data,
        isOverview: position < 0,
        isActive: activeNodes.has(node.id),
        isError: activeStep?.kind === "error",
        offPath: hasPaths && nodeOnPath.get(node.id) === false,
      },
    };
  });

  return { ...graph, nodes, edges };
}

/** First step on the path that uses this node (as either end), or -1. */
export function firstStepForNode(
  steps: ParsedFlowStep[],
  onPath: number[],
  nodeId: string,
): number {
  return onPath.findIndex((idx) => endpoints(steps[idx].edge).includes(nodeId));
}

/**
 * First step on the path drawn by this edge (`from->to:kind`), starting after
 * the current position so repeated clicks walk through every use, or -1.
 */
export function nextStepForEdge(
  steps: ParsedFlowStep[],
  onPath: number[],
  edgeId: string,
  position: number,
): number {
  const matches = onPath
    .map((idx, i) => ({ i, step: steps[idx] }))
    .filter(({ step }) => {
      const [from, to] = endpoints(step.edge);
      return `${from}->${to}:${step.kind ?? "request"}` === edgeId;
    })
    .map(({ i }) => i);
  if (matches.length === 0) return -1;
  return matches.find((i) => i > position) ?? matches[0];
}
