package dk.aau.sw3.p32operate.business.exceptions;

public class ActuatorNotFoundException extends RuntimeException {
    public ActuatorNotFoundException(int id) {
        super("Actuator with id: "+id+" was not found");
    }
}
