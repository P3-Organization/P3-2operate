package dk.aau.sw3.p32operate.business.exceptions;

public class InvalidActuatorTypeException extends RuntimeException {
    public InvalidActuatorTypeException(int id) {
        super("The actuator with id: "+id+" was not of the expected type");
    }
}
