package ga.inptic.vaccination.exception;

/** Levée quand une règle de gestion (R1, R2, R3...) n'est pas respectée. */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
