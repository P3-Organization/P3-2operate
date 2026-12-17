# P3-2operate
This is the github repository for the P3 project, group 5

## First time setup

The project uses a PostgreSQL database running in a docker environment.
To connect to the database, create a .env file in the root directory, with the
variables DB_USERNAME and  DB_PASSWORD . By standard, you should use the
username Postgres and the password should just be password (Or change these values in the application.properties)

To start the docker container, open a terminal in the project root directory and use the command `docker compose up -d`. Once the container has been started, run the program once. This will create and populate the tables using flyway.

Next, to start the server that simulates the motel, go into the mock-api directory (run `cd mock-api` from the project root). In there, run `npm install` and then `npm run dev`. The simulation server should now be running.

Now, start the program, and access the website using `localhost:8080`.

By default a test user is created with the following credentials:

Username: TestUser

Password: 12345678

To create your own user, press register on the login page. Fill in the information, and write "1234" for the admin code. 

Now login with your user (or the test user), and the application can be used. 