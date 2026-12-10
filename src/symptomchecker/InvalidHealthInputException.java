package symptomchecker;

public class InvalidHealthInputException extends Exception {
    public InvalidHealthInputException(String message) {
        super(message);
    }
}