package cl.vicente.tasks.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

    public EmailAlreadyRegisteredException(String email) {
        super("A user with email " + email + " already exists");
    }
}
