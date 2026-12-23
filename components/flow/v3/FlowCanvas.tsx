'use client';

import '@xyflow/react/dist/base.css';
import '../../diagram/diagram.css';
import './flow.css';

import {
  ReactFlow,
  ReactFlowProvider,
  ViewportPortal,
  useReactFlow,
  type OnNodesChange,
  type XYPosition,
} from '@xyflow/react';
import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { cn } from '../../../lib/utils';
import {
  FIT_PADDING,
  MIN_READABLE_ZOOM,
  type SerializedLayout,
} from '../../diagram/layout-types';
import type {
  FlowDirection,
  FlowGroup,
  FlowLayoutMode,
  FlowNode,
  ParsedFlowStep,
} from '../types';
import { GroupLabel, GroupNode } from './GroupNode';
import { IosNode } from './IosNode';
import { StepEdge } from './StepEdge';
import { buildFlowGraphFromPrecomputed, type ClientFlowGraph } from './graph';
import { applyNodeOverrides, clampToRect, layoutIdentity, type NodeOverrides } from './drag';

export interface FlowCanvasControls {
  zoomIn: () => void;
  zoomOut: () => void;
  fitView: () => void;
  /** Put every dragged node back where the layout placed it. */
  resetLayout: () => void;
}

export interface FlowCanvasLayoutMeta {
  canvasHeight: number;
  panMode: boolean;
  /** True once the reader has dragged a node away from the computed layout. */
  rearranged: boolean;
}

export interface FlowCanvasProps {
  flowKey: string;
  nodes: FlowNode[];
  steps: ParsedFlowStep[];
  groups?: FlowGroup[];
  layoutMode?: FlowLayoutMode;
  direction?: FlowDirection;
  activeStepIndex: number;
  reducedMotion: boolean;
  precomputed?: SerializedLayout[];
  onControlsReady?: (controls: FlowCanvasControls | null) => void;
  onLayoutChange?: (meta: FlowCanvasLayoutMeta) => void;
  /** Readers may drag nodes to rearrange the diagram (never persisted). */
  draggable?: boolean;
}

const NODE_TYPES = {
  ios: IosNode,
  group: GroupNode,
};

const EDGE_TYPES = {
  step: StepEdge,
};

function useContainerWidth(ref: React.RefObject<HTMLDivElement | null>): number {
  const [width, setWidth] = useState<number>(360);

  useEffect(() => {
    const el = ref.current;
    if (!el) return;

    const measure = () => {
      const next = Math.round(el.getBoundingClientRect().width);
      if (next > 0) {
        setWidth((prev) => (Math.abs(prev - next) >= 2 ? next : prev));
      }
    };

    measure();

    if (typeof ResizeObserver === 'undefined') {
      window.addEventListener('resize', measure);
      return () => window.removeEventListener('resize', measure);
    }

    let timer: ReturnType<typeof setTimeout> | undefined;
    const observer = new ResizeObserver(() => {
      if (timer) clearTimeout(timer);
      timer = setTimeout(measure, 80);
    });
    observer.observe(el);

    return () => {
      if (timer) clearTimeout(timer);
      observer.disconnect();
    };
  }, [ref]);

  return width;
}

function FlowCanvasInner({
  flowKey,
  nodes,
  steps,
  groups,
  layoutMode = 'flow',
  direction: preferredDirection,
  activeStepIndex,
  reducedMotion,
  precomputed,
  onControlsReady,
  onLayoutChange,
  draggable = true,
}: FlowCanvasProps) {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const containerWidth = useContainerWidth(containerRef);
  const reactFlow = useReactFlow();
  const [fallbackGraph, setFallbackGraph] = useState<ClientFlowGraph | null>(null);

  useEffect(() => {
    if (precomputed) return;
    let cancelled = false;
    import('./layout').then(({ computeFlowGraph }) => {
      if (cancelled) return;
      const res = computeFlowGraph({
        nodes,
        steps,
        groups,
        layoutMode,
        direction: preferredDirection,
        containerWidth,
        activeStepIndex,
        reducedMotion,
      });
      setFallbackGraph({
        nodes: res.nodes,
        edges: res.edges,
        direction: res.layout.direction,
        bounds: res.layout.bounds,
        zoom: res.layout.zoom,
        panMode: res.layout.panMode,
        canvasHeight: res.layout.canvasHeight,
      });
    });
    return () => {
      cancelled = true;
    };
  }, [
    precomputed,
    nodes,
    steps,
    groups,
    layoutMode,
    preferredDirection,
    containerWidth,
    activeStepIndex,
    reducedMotion,
  ]);

  const graph = useMemo<ClientFlowGraph>(() => {
    if (precomputed) {
      return buildFlowGraphFromPrecomputed({
        nodes,
        steps,
        precomputed,
        containerWidth,
        activeStepIndex,
        reducedMotion,
      });
    }
    return (
      fallbackGraph ?? {
        nodes: [],
        edges: [],
        direction: 'TB',
        bounds: { width: 320, height: 240 },
        zoom: 1,
        panMode: false,
        canvasHeight: 240,
      }
    );
  }, [
    precomputed,
    fallbackGraph,
    nodes,
    steps,
    containerWidth,
    activeStepIndex,
    reducedMotion,
  ]);

  const { panMode, canvasHeight, direction, bounds, zoom } = graph;

  // Dragged positions belong to one computed layout: a new variant, direction or
  // width bucket starts from the clean layout again (no stale offsets).
  const layoutId = layoutIdentity(flowKey, direction, bounds);
  const [overrides, setOverrides] = useState<NodeOverrides>({ layoutId, positions: {} });
  const positions = overrides.layoutId === layoutId ? overrides.positions : null;
  const rearranged = positions !== null && Object.keys(positions).length > 0;

  const display = useMemo(
    () => applyNodeOverrides(graph, positions, draggable),
    [graph, positions, draggable],
  );

  const handleNodesChange = useCallback<OnNodesChange>(
    (changes) => {
      const moves = changes.getByType('position').filter((c) => c.position);
      if (moves.length === 0) return;
      // Keep dragged nodes inside the visible canvas so nothing is ever clipped
      // (§3.1). In pan mode the canvas scrolls, so only the layout origin bounds it.
      const vp = reactFlow.getViewport();
      const visible = panMode
        ? null
        : {
            x: -vp.x / vp.zoom,
            y: -vp.y / vp.zoom,
            width: containerWidth / vp.zoom,
            height: canvasHeight / vp.zoom,
          };
      setOverrides((prev) => {
        const next: Record<string, XYPosition> =
          prev.layoutId === layoutId ? { ...prev.positions } : {};
        for (const move of moves) {
          const node = graph.nodes.find((n) => n.id === move.id);
          if (!node || node.type !== 'ios') continue;
          next[move.id] = visible
            ? clampToRect(move.position!, node.data.width, node.data.height, visible)
            : move.position!;
        }
        return { layoutId, positions: next };
      });
    },
    [reactFlow, panMode, containerWidth, canvasHeight, layoutId, graph.nodes],
  );

  const resetLayout = useCallback(() => {
    setOverrides({ layoutId, positions: {} });
  }, [layoutId]);
  // §3.3a: pan hint only on MEASURED overflow, never when everything fits.
  const [hasHorizontalOverflow, setHasHorizontalOverflow] = useState(false);
  const [overflowSide, setOverflowSide] = useState<'left' | 'right' | null>(null);

  useEffect(() => {
    onLayoutChange?.({ canvasHeight, panMode, rearranged });
  }, [canvasHeight, panMode, rearranged, onLayoutChange]);

  useEffect(() => {
    onControlsReady?.({
      zoomIn: () => reactFlow.zoomIn({ duration: reducedMotion ? 0 : 200 }),
      zoomOut: () => reactFlow.zoomOut({ duration: reducedMotion ? 0 : 200 }),
      fitView: () =>
        reactFlow.fitView({
          padding: FIT_PADDING,
          duration: reducedMotion ? 0 : 200,
        }),
      resetLayout,
    });
    return () => onControlsReady?.(null);
  }, [reactFlow, reducedMotion, onControlsReady, resetLayout]);

  // Measure actual rendered overflow (§3.3a): only show pan hint when content really exceeds the canvas.
  const measureOverflow = useCallback(() => {
    const el = containerRef.current;
    if (!el) return;
    const canvas = el.querySelector<HTMLElement>('.react-flow');
    const vpEl = el.querySelector<HTMLElement>('.react-flow__viewport');
    if (!canvas || !vpEl) return;
    const cRect = canvas.getBoundingClientRect();
    const nodes = [...el.querySelectorAll<HTMLElement>('.react-flow__node')];
    let rightOverflow = 0;
    let leftOverflow = 0;
    for (const n of nodes) {
      const r = n.getBoundingClientRect();
      rightOverflow = Math.max(rightOverflow, r.right - cRect.right);
      leftOverflow = Math.max(leftOverflow, cRect.left - r.left);
    }
    const overflowRight = rightOverflow > 1;
    const overflowLeft = leftOverflow > 1;
    setHasHorizontalOverflow(overflowRight || overflowLeft);
    setOverflowSide(overflowRight ? 'right' : overflowLeft ? 'left' : null);
  }, []);

  // Fit on mount, container resize, and variant change — never on step change (§3.1, §3.4).
  // Center directly on computed bounds × zoom so we never clip the top node or race with fitView.
  useEffect(() => {
    const applyCenteredViewport = () => {
      const scaledW = bounds.width * zoom;
      const scaledH = bounds.height * zoom;
      const xOffset = panMode
        ? scaledW < containerWidth
          ? Math.round((containerWidth - scaledW) / 2)
          : 12
        : Math.round((containerWidth - scaledW) / 2);
      const yOffset = panMode
        ? scaledH < canvasHeight
          ? Math.round((canvasHeight - scaledH) / 2)
          : 12
        : Math.round((canvasHeight - scaledH) / 2);
      reactFlow.setViewport(
        { x: xOffset, y: yOffset, zoom },
        { duration: 0 },
      );
      requestAnimationFrame(() => measureOverflow());
    };

    const frame = requestAnimationFrame(applyCenteredViewport);
    return () => cancelAnimationFrame(frame);
  }, [
    reactFlow,
    flowKey,
    containerWidth,
    direction,
    panMode,
    canvasHeight,
    bounds.width,
    bounds.height,
    zoom,
    measureOverflow,
  ]);

  return (
    <div
      ref={containerRef}
      className="flow-v3-canvas relative h-full w-full"
      onDoubleClick={() => {
        if (!panMode) {
          reactFlow.fitView({
            padding: FIT_PADDING,
            minZoom: MIN_READABLE_ZOOM,
            duration: reducedMotion ? 0 : 200,
          });
        }
      }}
    >
      <ReactFlow
        nodes={display.nodes}
        edges={display.edges}
        nodeTypes={NODE_TYPES}
        edgeTypes={EDGE_TYPES}
        onNodesChange={handleNodesChange}
        onNodeDragStop={measureOverflow}
        nodesDraggable={draggable}
        nodeDragThreshold={4}
        autoPanOnNodeDrag={false}
        nodesConnectable={false}
        elementsSelectable={false}
        zoomOnScroll={false}
        panOnScroll={false}
        preventScrolling={false}
        zoomOnPinch={panMode}
        zoomOnDoubleClick={false}
        panOnDrag={panMode}
        minZoom={MIN_READABLE_ZOOM}
        maxZoom={2}
        proOptions={{ hideAttribution: true }}
        onMoveEnd={measureOverflow}
      >
        <ViewportPortal>
          {graph.nodes.map((node) =>
            node.type === 'group' ? (
              <GroupLabel
                key={node.id}
                label={node.data.label}
                x={node.position.x}
                y={node.position.y}
                width={node.data.width}
              />
            ) : null,
          )}
        </ViewportPortal>
      </ReactFlow>
      {hasHorizontalOverflow && (
        <>
          {/* fade edge on the overflowing side (§3.3a) */}
          <div
            aria-hidden="true"
            className={cn(
              'pointer-events-none absolute inset-y-0 w-8',
              overflowSide === 'left'
                ? 'left-0 bg-gradient-to-r from-grouped to-transparent'
                : 'right-0 bg-gradient-to-l from-grouped to-transparent',
            )}
          />
          <div className="pointer-events-none absolute right-2.5 bottom-2.5 rounded-pill border border-border bg-card/90 px-2.5 py-1 text-caption-1 font-medium text-muted-foreground shadow-xs">
            Drag to see more →
          </div>
        </>
      )}
    </div>
  );
}

/**
 * Read-only React Flow presentation canvas, dynamically imported on demand.
 */
export function FlowCanvas(props: FlowCanvasProps) {
  return (
    <ReactFlowProvider>
      <FlowCanvasInner {...props} />
    </ReactFlowProvider>
  );
}
