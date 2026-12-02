import type { ActuatorState } from "./actuatorState.js";

export interface PumpSimulationState {
    actuatorId: number;
    roomId: number;
    state: ActuatorState;
    temperature: number;
    humidity: number;
}

