import { pool } from "../database/database.js";
import type { SimulationState } from "../models/simulationState.js";

export const simulationStates: SimulationState[] = [];

export async function initializeSimulation(): Promise<void> {

}