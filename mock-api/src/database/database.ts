import { Pool } from "pg";

console.log("Username loaded:", !!process.env.DB_USERNAME);
console.log("Password loaded:", !!process.env.DB_PASSWORD);


export const pool = new Pool({
    host: "localhost",
    port: 5432,
    database: "postgres",
    user: process.env.DB_USERNAME,
    password: process.env.DB_PASSWORD
});