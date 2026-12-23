'use client';

import {
  BaseEdge,
  EdgeLabelRenderer,
  getSmoothStepPath,
  useReactFlow,
  type Edge,
  type EdgeProps,
} from '@xyflow/react';
import type { PointerEvent as ReactPointerEvent } from 'react';
import {
  EDGE_RADIUS,
  buildBendPath,
  buildSkipRankPath,
  buildTreeBusPath,
  type LayoutDirection,
} from '../../diagram/layout-types';
import { cn } from '../../../lib/utils';
import type { FlowEdgeKind } from '../types';
import { useEdgeEdit } from './edge-edit';

export interface StepEdgeData extends Record<string, unknown> {
  activeStepNumber: number | null;
  isActive: boolean;
  isVisited: boolean;
  kind: FlowEdgeKind;
  label?: string;
  reducedMotion: boolean;
  offsetX: number;
  offsetY: number;
  isTreeEdge: boolean;
  direction: LayoutDirection;
  skipLaneCoord?: number;
  /** §6.3 pill box from the layout (top-left, flow units); absent = no collision-free spot. */
  labelBox?: { x: number; y: number; width: number; height: number };
  /** Compact layouts show only the active edge's pill while stepping. */
  compact?: boolean;
  isOverview?: boolean;
  /** An endpoint was dragged by the reader: route live, ignore precomputed lanes/boxes. */
  moved?: boolean;
  /** Reader-dragged lane (LR: y, TB: x, flow units); the edge routes through it. */
  bend?: number;
  /** Drawn by another alternate path than the one being walked (quieter, dotted). */
  offPath?: boolean;
}

export type FlowStepEdge = Edge<StepEdgeData, 'step'>;

function getEdgeStrokeColor(
  isActive: boolean,
  isVisited: boolean,
  kind: FlowEdgeKind,
): string {
  const base = kind === 'error' ? 'var(--destructive)' : 'var(--primary)';
  if (isActive) return base;
  if (isVisited) return `color-mix(in oklab, ${base} 55%, transparent)`;
  return 'var(--border-strong)';
}

/**
 * Custom React Flow edge with smoothstep/elbow routing, ±10px parallel offsets,
 * single active step badge, and optional edge label pill.
 */
export function StepEdge({
  id,
  sourceX,
  sourceY,
  targetX,
  targetY,
  sourcePosition,
  targetPosition,
  data,
}: EdgeProps<FlowStepEdge>) {
  const isActive = data?.isActive ?? false;
  const isVisited = data?.isVisited ?? false;
  const kind = data?.kind ?? 'request';
  const reducedMotion = data?.reducedMotion ?? false;
  const activeStepNumber = data?.activeStepNumber ?? null;
  const offsetX = data?.offsetX ?? 0;
  const offsetY = data?.offsetY ?? 0;
  const isTreeEdge = data?.isTreeEdge ?? false;
  const direction = data?.direction ?? 'LR';
  const bend = data?.bend;
  const offPath = data?.offPath ?? false;
  const moved = (data?.moved ?? false) || bend !== undefined;
  const skipLaneCoord = moved ? undefined : data?.skipLaneCoord;
  const { setBend, editable } = useEdgeEdit();
  const { screenToFlowPosition } = useReactFlow();

  const sx = sourceX + offsetX;
  const sy = sourceY + offsetY;
  const tx = targetX + offsetX;
  const ty = targetY + offsetY;

  let edgePath: string;
  let labelX: number;
  let labelY: number;

  if (bend !== undefined) {
    const bent = buildBendPath(sx, sy, tx, ty, direction, bend);
    edgePath = bent.path;
    labelX = bent.labelX;
    labelY = bent.labelY;
  } else if (isTreeEdge) {
    const bus = buildTreeBusPath(sx, sy, tx, ty);
    edgePath = bus.path;
    labelX = bus.labelX;
    labelY = bus.labelY;
  } else if (skipLaneCoord !== undefined) {
    const skip = buildSkipRankPath(sx, sy, tx, ty, direction, skipLaneCoord);
    edgePath = skip.path;
    labelX = skip.labelX;
    labelY = skip.labelY;
  } else {
    [edgePath, labelX, labelY] = getSmoothStepPath({
      sourceX: sx,
      sourceY: sy,
      sourcePosition,
      targetX: tx,
      targetY: ty,
      targetPosition,
      borderRadius: EDGE_RADIUS,
    });
  }

  const stroke = getEdgeStrokeColor(isActive, isVisited, kind);
  // Off-path edges (another alternate path) stay visible but quieter: thinner and dotted.
  const strokeWidth = isActive ? 2.5 : isVisited ? 2 : offPath ? 1.25 : 1.5;
  const dash = offPath ? '2 4' : kind === 'response' ? '6 4' : undefined;

  // Bend handle: drag across the flow axis to move the edge's lane (IcePanel-style),
  // double-click to straighten. Pointer-only enhancement; Reset undoes it.
  // Window listeners (not pointer capture): the handle element can be replaced
  // while React Flow re-renders the edge, which would drop a capture mid-drag.
  const handlePointerDown = (e: ReactPointerEvent<HTMLDivElement>) => {
    if (!editable || e.button !== 0) return;
    e.stopPropagation();
    e.preventDefault();
    const pointerId = e.pointerId;
    const onMove = (ev: PointerEvent) => {
      if (ev.pointerId !== pointerId) return;
      const p = screenToFlowPosition({ x: ev.clientX, y: ev.clientY });
      setBend(id, direction === 'LR' ? p.y : p.x);
    };
    const onUp = (ev: PointerEvent) => {
      if (ev.pointerId !== pointerId) return;
      window.removeEventListener('pointermove', onMove);
      window.removeEventListener('pointerup', onUp);
      window.removeEventListener('pointercancel', onUp);
    };
    window.addEventListener('pointermove', onMove);
    window.addEventListener('pointerup', onUp);
    window.addEventListener('pointercancel', onUp);
  };
  const markerId = `flow-arrow-${id.replace(/[^a-zA-Z0-9_-]/g, '_')}`;

  // §6.2: Offset badge 14px perpendicular to the line (above for LR, right for TB)
  const badgeOffsetX = direction === 'LR' ? 0 : 14;
  const badgeOffsetY = direction === 'LR' ? -14 : 0;

  // §6.3: the pill box is placed by the layout so it never overlaps a node, a badge,
  // another pill or the canvas edge. Compact layouts (narrow cards) draw only the
  // active edge's pill while stepping; the step text already explains the hop.
  // After a drag the precomputed box is stale: put the same-size pill at the live
  // edge midpoint, on the side opposite the step badge (below for LR, left for TB).
  // The step badge sits at the midpoint (offset sideways); slide the bend handle
  // along the line, past the badge, so the two never overlap.
  const handleShiftX = activeStepNumber !== null && direction === 'LR' ? 22 : 0;
  const handleShiftY = activeStepNumber !== null && direction === 'TB' ? 22 : 0;
  // A bent edge puts its pill on the outer side of the lane (away from the
  // straight edges between the same nodes); a dragged node keeps the side
  // opposite the badge.
  const outer =
    bend !== undefined
      ? direction === 'LR'
        ? bend >= (sy + ty) / 2
        : bend >= (sx + tx) / 2
      : direction === 'LR';
  const labelBox =
    moved && data?.labelBox
      ? {
          ...data.labelBox,
          // Same side as the badge (TB right / LR above): slide past it along the line.
          x:
            direction === 'LR'
              ? outer
                ? labelX - data.labelBox.width / 2
                : labelX + 14
              : outer
                ? labelX + 14
                : labelX - data.labelBox.width - 14,
          y:
            direction === 'LR'
              ? outer
                ? labelY + 14 - data.labelBox.height / 2
                : labelY - 14 - data.labelBox.height / 2
              : outer
                ? labelY + 14
                : labelY - data.labelBox.height / 2,
        }
      : data?.labelBox;
  const showLabel =
    Boolean(data?.label && labelBox) &&
    (!data?.compact || data?.isOverview || isActive);

  return (
    <>
      <defs>
        <marker
          id={markerId}
          viewBox="0 0 10 10"
          refX="14"
          refY="5"
          markerWidth="10"
          markerHeight="10"
          markerUnits="userSpaceOnUse"
          orient="auto-start-reverse"
        >
          <path d="M 1 1.5 L 9.5 5 L 1 8.5 z" fill={stroke} />
        </marker>
      </defs>

      <BaseEdge
        id={id}
        path={edgePath}
        markerEnd={`url(#${markerId})`}
        style={{
          stroke,
          strokeWidth,
          strokeDasharray: dash,
        }}
      />

      {isActive && !reducedMotion && (
        <circle r={4} fill={stroke} className="pointer-events-none">
          <animateMotion
            dur="0.6s"
            calcMode="spline"
            keyTimes="0;1"
            keySplines="0.32 0.72 0 1"
            repeatCount="indefinite"
            path={edgePath}
          />
        </circle>
      )}

      {isActive && activeStepNumber !== null && (
        <EdgeLabelRenderer>
          <div
            style={{
              transform: `translate(-50%, -50%) translate(${labelX + badgeOffsetX}px, ${labelY + badgeOffsetY}px)`,
            }}
            className={cn(
              'nodrag nopan pointer-events-none absolute z-10 flex h-[22px] w-[22px] items-center justify-center rounded-pill text-[12px] font-bold leading-none tabular-nums shadow-xs',
              kind === 'error'
                ? 'bg-destructive text-destructive-foreground'
                : 'bg-primary text-primary-foreground',
            )}
          >
            {activeStepNumber}
          </div>
        </EdgeLabelRenderer>
      )}

      {showLabel && labelBox && (
        <EdgeLabelRenderer>
          <div
            data-edge-label=""
            style={{
              width: labelBox.width,
              height: labelBox.height,
              transform: `translate(${labelBox.x}px, ${labelBox.y}px)`,
            }}
            className="nodrag nopan pointer-events-none absolute z-10 left-0 top-0 flex items-center justify-center whitespace-nowrap rounded-pill border border-border bg-card text-[12px] font-medium leading-none text-foreground shadow-xs"
          >
            {data?.label}
          </div>
        </EdgeLabelRenderer>
      )}

      {editable && (
        <EdgeLabelRenderer>
          <div
            aria-hidden="true"
            data-bend-handle=""
            data-bent={bend !== undefined ? '' : undefined}
            title="Drag to reroute · double-click to straighten"
            onPointerDown={handlePointerDown}
            onDoubleClick={(e) => {
              e.stopPropagation();
              setBend(id, null);
            }}
            style={{
              transform: `translate(-50%, -50%) translate(${labelX + handleShiftX}px, ${labelY + handleShiftY}px)`,
            }}
            className={cn(
              'flow-bend-handle nodrag nopan pointer-events-auto absolute left-0 top-0 flex h-6 w-6 touch-none items-center justify-center',
              direction === 'LR' ? 'cursor-ns-resize' : 'cursor-ew-resize',
            )}
          >
            <span className="block h-2.5 w-2.5 rounded-pill border-2 border-primary bg-card shadow-xs" />
          </div>
        </EdgeLabelRenderer>
      )}
    </>
  );
}
