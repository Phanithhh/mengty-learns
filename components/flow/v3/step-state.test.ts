import { describe, expect, it } from 'vitest';
import { buildBendPath, roundedPolyline } from '../../diagram/layout-types';
import type { ParsedFlowStep } from '../types';
import type { ClientFlowGraph } from './graph';
import {
  applyStepState,
  firstStepForNode,
  listPaths,
  nextStepForEdge,
  pathStepIndices,
} from './step-state';

const step = (edge: string, extra: Partial<ParsedFlowStep> = {}): ParsedFlowStep => ({
  edge,
  text: edge,
  kind: 'request',
  ...extra,
});

// Hub calls the partner; it either answers (Success) or times out and the hub queries status (Timeout).
const STEPS: ParsedFlowStep[] = [
  step('app->hub'),
  step('hub->net'),
  step('net->hub', { kind: 'response', path: 'Success' }),
  step('hub->net', { path: 'Timeout', kind: 'error' }),
  step('hub->db', { path: 'Timeout' }),
  step('hub->app', { kind: 'response' }),
];

function graph(): ClientFlowGraph {
  const node = (id: string) => ({
    id,
    type: 'ios' as const,
    position: { x: 0, y: 0 },
    data: { isActive: false, isOverview: true, isError: false } as never,
  });
  const edge = (from: string, to: string, kind = 'request') => ({
    id: `${from}->${to}:${kind}`,
    type: 'step' as const,
    source: from,
    target: to,
    data: { isActive: false, isVisited: false, activeStepNumber: null } as never,
  });
  return {
    nodes: ['app', 'hub', 'net', 'db'].map(node),
    edges: [
      edge('app', 'hub'),
      edge('hub', 'net'),
      edge('net', 'hub', 'response'),
      edge('hub', 'net', 'error'),
      edge('hub', 'db'),
      edge('hub', 'app', 'response'),
    ],
    direction: 'TB',
    bounds: { width: 400, height: 400 },
    zoom: 1,
    panMode: false,
    canvasHeight: 400,
  };
}

describe('alternate paths', () => {
  it('lists paths in authored order and walks shared + own steps', () => {
    expect(listPaths(STEPS)).toEqual(['Success', 'Timeout']);
    expect(pathStepIndices(STEPS, 'Success')).toEqual([0, 1, 2, 5]);
    expect(pathStepIndices(STEPS, 'Timeout')).toEqual([0, 1, 3, 4, 5]);
    expect(listPaths([step('a->b')])).toEqual([]);
    expect(pathStepIndices([step('a->b'), step('b->a')], null)).toEqual([0, 1]);
  });

  it('numbers the active edge by its place on the path and marks other paths off-path', () => {
    const onPath = pathStepIndices(STEPS, 'Timeout');
    const out = applyStepState(graph(), STEPS, onPath, 3); // hub->db, 4th step on Timeout
    const byId = Object.fromEntries(out.edges.map((e) => [e.id, e.data!]));
    expect(byId['hub->db:request']).toMatchObject({ isActive: true, activeStepNumber: 4 });
    expect(byId['hub->net:error']).toMatchObject({ isVisited: true, offPath: false });
    expect(byId['net->hub:response']).toMatchObject({ isVisited: false, offPath: true });
    expect(byId['hub->app:response']).toMatchObject({ isVisited: false, isActive: false });
    const nodes = Object.fromEntries(out.nodes.map((n) => [n.id, n.data as Record<string, unknown>]));
    expect(nodes.db).toMatchObject({ isActive: true, offPath: false });
    expect(nodes.app).toMatchObject({ isActive: false, isOverview: false });
  });

  it('marks nodes used only by the other path as off-path', () => {
    const out = applyStepState(graph(), STEPS, pathStepIndices(STEPS, 'Success'), -1);
    const db = out.nodes.find((n) => n.id === 'db')!.data as Record<string, unknown>;
    expect(db.offPath).toBe(true);
    expect(db.isOverview).toBe(true);
  });

  it('has no off-path marks without paths', () => {
    const steps = STEPS.map(({ path: _p, ...rest }) => rest as ParsedFlowStep);
    const out = applyStepState(graph(), steps, pathStepIndices(steps, null), 0);
    expect(out.edges.some((e) => e.data?.offPath)).toBe(false);
  });
});

describe('click to jump', () => {
  const onPath = pathStepIndices(STEPS, 'Timeout');

  it('jumps to the first step that uses a node', () => {
    expect(firstStepForNode(STEPS, onPath, 'db')).toBe(3);
    expect(firstStepForNode(STEPS, onPath, 'hub')).toBe(0);
    expect(firstStepForNode(STEPS, pathStepIndices(STEPS, 'Success'), 'db')).toBe(-1);
  });

  it('walks through every use of an edge on repeated clicks', () => {
    const s = [step('a->b'), step('b->a', { kind: 'response' }), step('a->b')];
    const all = pathStepIndices(s, null);
    expect(nextStepForEdge(s, all, 'a->b:request', -1)).toBe(0);
    expect(nextStepForEdge(s, all, 'a->b:request', 0)).toBe(2);
    expect(nextStepForEdge(s, all, 'a->b:request', 2)).toBe(0);
    expect(nextStepForEdge(s, all, 'x->y:request', 0)).toBe(-1);
  });
});

describe('edge bend path', () => {
  it('routes TB edges through a vertical lane on either side', () => {
    const right = buildBendPath(100, 0, 100, 200, 'TB', 260);
    expect(right.labelX).toBe(260);
    expect(right.path).toContain('260');
    const left = buildBendPath(100, 0, 100, 200, 'TB', -40);
    expect(left.labelX).toBe(-40);
    expect(left.path.startsWith('M 100 0')).toBe(true);
    expect(left.path.endsWith('L 100 200')).toBe(true);
  });

  it('routes LR edges through a horizontal lane', () => {
    const above = buildBendPath(0, 100, 300, 100, 'LR', 20);
    expect(above.labelY).toBe(20);
    expect(above.labelX).toBe(150);
  });

  it('rounds corners without overshooting short segments', () => {
    expect(roundedPolyline([[0, 0], [0, 4], [100, 4]], 8)).toBe('M 0 0 L 0 2 Q 0 4 2 4 L 100 4');
    expect(roundedPolyline([[0, 0], [10, 0]], 8)).toBe('M 0 0 L 10 0');
  });
});

describe('step path schema', () => {
  const nodes = [
    { id: 'a', label: 'A', icon: 'user', category: 'client' },
    { id: 'b', label: 'B', icon: 'service', category: 'service' },
  ];

  it('accepts two or more named paths', async () => {
    const { FlowPropsSchema } = await import('../../diagram/types');
    const ok = FlowPropsSchema.safeParse({
      id: 'f',
      nodes,
      steps: [
        { edge: 'a->b', text: 'go' },
        { edge: 'b->a', text: 'ok', path: 'Success' },
        { edge: 'b->a', text: 'fail', kind: 'error', path: 'Timeout' },
      ],
    });
    expect(ok.success).toBe(true);
  });

  it('rejects a single named path and over-long names', async () => {
    const { FlowPropsSchema } = await import('../../diagram/types');
    const one = FlowPropsSchema.safeParse({
      id: 'f',
      nodes,
      steps: [{ edge: 'a->b', text: 'go' }, { edge: 'b->a', text: 'ok', path: 'Success' }],
    });
    expect(one.success).toBe(false);
    const long = FlowPropsSchema.safeParse({
      id: 'f',
      nodes,
      steps: [
        { edge: 'a->b', text: 'go', path: 'A very long path name' },
        { edge: 'b->a', text: 'ok', path: 'B' },
      ],
    });
    expect(long.success).toBe(false);
  });
});
