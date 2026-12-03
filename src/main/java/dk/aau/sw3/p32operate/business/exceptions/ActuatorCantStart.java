package dk.aau.sw3.p32operate.business.exceptions;

public class ActuatorCantStart extends RuntimeException {
    public ActuatorCantStart(int id) {
        super("The actuator with id "+id+" cant be started");
    }
}
