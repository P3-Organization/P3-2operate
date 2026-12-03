import express from "express";
import {startPump, stopPump, chargeBattery, dischargeBattery, stopBattery, initializeSimulation, startSimulation} from "./services/simulationService.js";

const app = express();
const port = 3000;

app.use(express.json());

// Health check
app.get("/health", (req, res) => {
    res.status(200).json({
        status: "OK"
    });
});

// Start pump
app.post("/pumps/:id/start", (req, res) => {
    const id = Number(req.params.id);
    if (!Number.isInteger(id) || id <= 0) {
        return res.status(400).json({
            message: "Invalid actuator ID"
        });
    }
    if (!startPump(id)) {
        return res.status(404).json({
            message: "Pump not found"
        });
    }
    console.log("Test");
    res.status(200).json({
        message: "Pump started"
    });
});

// Stop pump
app.post("/pumps/:id/stop", (req, res) => {
    const id = Number(req.params.id);

    if (!Number.isInteger(id) || id <= 0) {
        return res.status(400).json({
            message: "Invalid actuator ID"
        });
    }

    if (!stopPump(id)) {
        return res.status(404).json({
            message: "Pump not found"
        });
    }

    res.status(200).json({
        message: "Pump stopped"
    });
});

// Charge battery
app.post("/batteries/:id/charge", (req, res) => {
    const id = Number(req.params.id);

    if (!Number.isInteger(id) || id <= 0) {
        return res.status(400).json({
            message: "Invalid actuator ID"
        });
    }

    if (!chargeBattery(id)) {
        return res.status(404).json({
            message: "Battery not found"
        });
    }

    res.status(200).json({
        message: "Battery charging"
    });
});

// Discharge battery
app.post("/batteries/:id/discharge", (req, res) => {
    const id = Number(req.params.id);

    if (!Number.isInteger(id) || id <= 0) {
        return res.status(400).json({
            message: "Invalid actuator ID"
        });
    }

    if (!dischargeBattery(id)) {
        return res.status(404).json({
            message: "Battery not found"
        });
    }

    res.status(200).json({
        message: "Battery discharging"
    });
});

// Stop battery
app.post("/batteries/:id/stop", (req, res) => {
    const id = Number(req.params.id);

    if (!Number.isInteger(id) || id <= 0) {
        return res.status(400).json({
            message: "Invalid actuator ID"
        });
    }

    if (!stopBattery(id)) {
        return res.status(404).json({
            message: "Battery not found"
        });
    }

    res.status(200).json({
        message: "Battery stopped"
    });
});

// Initialize and start the server
await initializeSimulation();

app.listen(port, () => {
    console.log(`Mock API running on port ${port}`);

    startSimulation();
});
