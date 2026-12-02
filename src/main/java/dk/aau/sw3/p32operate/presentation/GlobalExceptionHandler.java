package dk.aau.sw3.p32operate.presentation;

import dk.aau.sw3.p32operate.business.exceptions.ActuatorNotFoundException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorStateException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorTypeException;
import dk.aau.sw3.p32operate.business.exceptions.RoomNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ActuatorNotFoundException.class)
    public ResponseEntity<String> handleActuatorNotFound(ActuatorNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(InvalidActuatorTypeException.class)
    public ResponseEntity<String> handleNotWrongActuatorType(InvalidActuatorTypeException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    @ExceptionHandler(InvalidActuatorStateException.class)
    public ResponseEntity<String> handleActuatorInWrongState(InvalidActuatorStateException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    @ExceptionHandler(RoomNotFoundException.class)
    public ResponseEntity<String> handleRoomNotFound(RoomNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
}
