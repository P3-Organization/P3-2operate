import express from "express";
import { pool } from "./database/database.js";


const app = express();
const port = 3000;

app.use(express.json());

app.get("/health", (req, res) => {
    res.status(200).json({
        status: "OK"
    });
});

app.listen(port, () => {
    console.log(`Mock API running on port ${port}`);
});

app.get("/rooms/:id/measurements", async (req, res) => {

    try {
        const id = Number(req.params.id);
        const result = await pool.query(`
            SELECT *
            FROM room_recordings
            WHERE room_id = $1
            ORDER BY time DESC, id DESC
                LIMIT 10
        `, [id]);

        res.status(200).json(result.rows);
    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Database query failed"
        });
    }
});



    app.get("/rooms/latest-measurements", async (req, res) => {

        try {

            const result = await pool.query(`
                SELECT DISTINCT
                ON (room_id)
                    room_id, temperature, humidity
                FROM room_recordings
                ORDER BY room_id, time DESC, id DESC`);

            res.status(200).json(result.rows);

        } catch (error) {
            console.error(error);

            res.status(500).json({
                message: "Database query failed"
            });
        }
    });


app.get("/api/v1/startPump/:id", (req, res) => {
    const id = Number(req.params.id);
    console.log(`Starting pump in room ${id}`);




});

app.get("/api/v1/stopPump/:id", (req, res) => {



});

app.get("/api/v1/startBattery/:id", (req, res) => {



});

app.get("/api/v1/stopBattery/:id", (req, res) => {



});

app.get("/database-test", async (req, res) => {
    try {
        const result = await pool.query("SELECT * FROM rooms");

        res.status(200).json(result.rows);
    } catch(error){
        console.error(error);

        res.status(500).json({
            message: "Database query failed"
        });
    }
});

app.get("/measurements-test", async (req, res) => {
    try {
        const result = await pool.query(`
            SELECT room_id, temperature, humidity, time
            FROM room_recordings
            ORDER BY time DESC, id DESC
            LIMIT 10
        `);

        res.status(200).json(result.rows);
    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Could not retrieve measurements"
        });
    }
});