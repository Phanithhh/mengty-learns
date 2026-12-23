"use client";

import { createContext, useContext } from "react";

/** Lets a StepEdge report a dragged bend lane back to the canvas that owns the state. */
export interface EdgeEditApi {
  /** Set the bend lane of an edge (flow units), or null to straighten it. */
  setBend: (edgeId: string, laneCoord: number | null) => void;
  /** Bend handles respond to pointers (follows the node-drag setting). */
  editable: boolean;
}

export const EdgeEditContext = createContext<EdgeEditApi>({
  setBend: () => {},
  editable: false,
});

export function useEdgeEdit(): EdgeEditApi {
  return useContext(EdgeEditContext);
}
