import { describe, expect, it } from 'vitest';
import { applyNodeOverrides, clampToRect, hasOverrides, layoutIdentity } from './drag';
import type { ClientFlowGraph } from './graph';

function graph(): ClientFlowGraph {
  const node = (id: string, x: number) => ({
    id,
    type: 'ios' as const,
    position: { x, y: 0 },
    draggable: false,
    selectable: false,
    data: { width: 160, height: 64 } as never,
  });
  return {
    nodes: [
      { id: 'group-g', type: 'group', position: { x: 0, y: 0 }, draggable: false, data: {} as never },
      node('a', 0),
      node('b', 232),
      node('c', 464),
    ],
    edges: [
      { id: 'a->b:request', type: 'step', source: 'a', target: 'b', data: { skipLaneCoord: 9 } as never },
      { id: 'b->c:request', type: 'step', source: 'b', target: 'c', data: {} as never },
    ],
    direction: 'LR',
    bounds: { width: 624, height: 64 },
    zoom: 1,
    panMode: false,
    canvasHeight: 240,
  };
}

describe('flow node dragging', () => {
  it('keys overrides to one computed layout', () => {
    const a = layoutIdentity('f-default', 'LR', { width: 624.2, height: 64 });
    expect(a).toBe('f-default|LR|624x64');
    expect(layoutIdentity('f-default', 'TB', { width: 624, height: 64 })).not.toBe(a);
    expect(layoutIdentity('f-other', 'LR', { width: 624, height: 64 })).not.toBe(a);
  });

  it('clamps a dragged node fully inside the visible canvas', () => {
    const rect = { x: -20, y: -10, width: 400, height: 200 };
    expect(clampToRect({ x: -100, y: -100 }, 160, 64, rect)).toEqual({ x: -20, y: -10 });
    expect(clampToRect({ x: 999, y: 999 }, 160, 64, rect)).toEqual({ x: 220, y: 126 });
    expect(clampToRect({ x: 50, y: 20 }, 160, 64, rect)).toEqual({ x: 50, y: 20 });
    // A node wider than the canvas pins to the left edge instead of going negative.
    expect(clampToRect({ x: 30, y: 0 }, 500, 64, rect).x).toBe(-20);
  });

  it('makes diagram nodes draggable but never groups', () => {
    const out = applyNodeOverrides(graph(), null, true);
    expect(out.nodes.find((n) => n.id === 'group-g')?.draggable).toBe(false);
    expect(out.nodes.filter((n) => n.type === 'ios').every((n) => n.draggable)).toBe(true);
    expect(applyNodeOverrides(graph(), null, false).nodes.some((n) => n.type === 'ios' && n.draggable)).toBe(false);
  });

  it('moves dragged nodes and flags only their edges for live routing', () => {
    const out = applyNodeOverrides(graph(), { positions: { a: { x: 10, y: 120 } } }, true);
    expect(out.nodes.find((n) => n.id === 'a')?.position).toEqual({ x: 10, y: 120 });
    expect(out.nodes.find((n) => n.id === 'b')?.position).toEqual({ x: 232, y: 0 });
    const ab = out.edges.find((e) => e.id === 'a->b:request')!;
    const bc = out.edges.find((e) => e.id === 'b->c:request')!;
    expect(ab.data?.moved).toBe(true);
    expect(ab.data?.skipLaneCoord).toBe(9); // StepEdge ignores it when moved
    expect(bc.data?.moved).toBeUndefined();
  });

  it('returns the untouched layout after a reset (no overrides)', () => {
    const g = graph();
    const out = applyNodeOverrides(g, { positions: {}, bends: {} }, true);
    expect(out.nodes.map((n) => n.position)).toEqual(g.nodes.map((n) => n.position));
    expect(out.edges).toEqual(g.edges);
  });

  it('routes a bent edge through its lane without moving nodes', () => {
    const out = applyNodeOverrides(graph(), { positions: {}, bends: { 'b->c:request': 300 } }, true);
    const bc = out.edges.find((e) => e.id === 'b->c:request')!;
    expect(bc.data?.bend).toBe(300);
    expect(out.edges.find((e) => e.id === 'a->b:request')!.data?.bend).toBeUndefined();
    expect(out.nodes.map((n) => n.position)).toEqual(graph().nodes.map((n) => n.position));
  });

  it('counts a bend as a rearrangement (shows Reset)', () => {
    expect(hasOverrides(null)).toBe(false);
    expect(hasOverrides({ positions: {}, bends: {} })).toBe(false);
    expect(hasOverrides({ positions: {}, bends: { e: 1 } })).toBe(true);
    expect(hasOverrides({ positions: { a: { x: 0, y: 0 } } })).toBe(true);
  });
});
