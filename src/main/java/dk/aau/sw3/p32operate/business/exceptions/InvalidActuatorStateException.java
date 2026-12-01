package dk.aau.sw3.p32operate.business.exceptions;

public class InvalidActuatorStateException extends RuntimeException {
    public InvalidActuatorStateException(int id) {
        super("The actuator with id "+id+" is not in a state where this operation is possible");
    }
}
