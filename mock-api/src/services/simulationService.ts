import { pool } from "../database/database.js";
import type { PumpSimulationState } from "../models/pumpSimulationState.js";
import type { BatterySimulationState } from "../models/batterySimulationState.js";

export const pumps: PumpSimulationState[] = [];
export const batteries: BatterySimulationState[] = [];

export async function initializePumps(): Promise<void> {
    const result = await pool.query(`
        SELECT DISTINCT ON (p.id)
        p.id AS actuator_id,
        p.room_id,
        a.state,
        r.temperature,
        r.humidity
        FROM pumps p
        JOIN actuators a ON p.id = a.id
        JOIN room_recordings r ON p.room_id = r.room_id
        ORDER BY p.id, r.time DESC, r.id DESC;
    `);
    pumps.length = 0;

    for (const row of result.rows) {
        const pump: PumpSimulationState = {
            actuatorId: row.actuator_id,
            roomId: row.room_id,
            state: row.state,
            temperature: row.temperature,
            humidity: row.humidity
        };

        pumps.push(pump);
    }
}

export async function initializeBatteries(): Promise<void> {
    const result = await pool.query(`
        SELECT DISTINCT ON (b.id)
            b.id AS actuator_id,
            a.state,
            b.capacity,
            r.level
        FROM batteries b
        JOIN actuators a ON b.id = a.id
        LEFT JOIN battery_records r ON b.id = r.battery_id
        ORDER BY b.id, r.time DESC, r.id DESC
    `);

    batteries.length = 0;

    for (const row of result.rows) {
        const battery: BatterySimulationState = {
            actuatorId: row.actuator_id,
            state: row.state,
            capacity: row.capacity,
            level: row.level ?? 0
        };

        batteries.push(battery);
    }
}

export async function initializeSimulation(): Promise<void> {
    await initializePumps();
    await initializeBatteries();

    console.log(`Initialized ${pumps.length} pumps`);
    console.log(`Initialized ${batteries.length} batteries`);
}

export function startPump(actuatorId: number): boolean {
    const pump = pumps.find(
        pump => pump.actuatorId === actuatorId
    );

    if (!pump) {
        return false;
    }

    pump.state = "ACTIVE";
    return true;
}

export function stopPump(actuatorId: number): boolean {
    const pump = pumps.find(
        pump => pump.actuatorId === actuatorId
    );

    if (!pump) {
        return false;
    }

    pump.state = "IDLE";
    return true;
}

export function chargeBattery(actuatorId: number): boolean {
    const battery = batteries.find(
        battery => battery.actuatorId === actuatorId)

    if(!battery){
        return false;
    }

    battery.state = "BATTERY_CHARGING"
    return true;
}

export function dischargeBattery(actuatorId: number): boolean {
    const battery = batteries.find(
        battery => battery.actuatorId === actuatorId)

    if(!battery){return false;}

    battery.state = "ACTIVE"
    return true;
}

export function stopBattery(actuatorId: number): boolean {
    const battery = batteries.find(
        battery => battery.actuatorId === actuatorId)

    if(!battery){return false;}

    battery.state = "IDLE"
    return true;
}

export function simulateTemperatures(): void {
    for (const pump of pumps) {
        if (pump.state === "ACTIVE") {
            pump.temperature += 0.3;
        } else {
            pump.temperature -= 0.2;
        }

        pump.temperature = Math.max(15, Math.min(35, pump.temperature));

        pump.temperature = Math.round(pump.temperature * 10) / 10;
    }
}

export function simulateBatteries(): void {
    for (const battery of batteries) {
        if (battery.state === "BATTERY_CHARGING") {
            battery.level += 2;
        } else if (battery.state === "ACTIVE") {
            battery.level -= 2;
        }

        battery.level = Math.max(0, Math.min(battery.capacity, battery.level));
    }
}

export async function saveRoomMeasurements(): Promise<void> {
    for (const pump of pumps) {
        await pool.query(`
            INSERT INTO room_recordings (
                room_id,
                time,
                temperature,
                humidity
            )
            VALUES ($1, LOCALTIMESTAMP, $2, $3)
        `, [
            pump.roomId,
            pump.temperature,
            pump.humidity
        ]);
    }
}



export async function saveBatteryMeasurements(): Promise<void> {
    for (const battery of batteries) {
        await pool.query(`
            INSERT INTO battery_records (
                battery_id,
                time,
                level
            )
            VALUES ($1, LOCALTIMESTAMP, $2)
        `, [
            battery.actuatorId,
            battery.level
        ]);
    }
}

export async function runSimulation(): Promise<void> {
    simulateTemperatures();
    simulateBatteries();

    await saveRoomMeasurements();
    await saveBatteryMeasurements();

    console.log("Simulation measurements saved");
}


const SIMULATION_INTERVAL = Number(process.env.SIMULATION_INTERVAL_MS ?? 300000);

if (!Number.isSafeInteger(SIMULATION_INTERVAL) || SIMULATION_INTERVAL <= 0 || SIMULATION_INTERVAL > 2147483647) {
    throw new Error("Invalid simulation interval");
}

export function startSimulation(): void {
    setTimeout(async () => {
        try {
            await runSimulation();
        } catch (error) {
            console.error("Simulation failed:", error);
        }
        startSimulation();
    }, SIMULATION_INTERVAL);
}
