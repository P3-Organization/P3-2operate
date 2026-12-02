import type { ActuatorState } from "./actuatorState.js";

export interface BatterySimulationState {
    actuatorId: number;
    state: ActuatorState;
    capacity: number;
    level: number;
}