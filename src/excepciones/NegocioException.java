package excepciones;

/**
 * Excepción personalizada para validar las reglas de negocio de CoopeTica R.L.
 *
 * @author abbyd
 */
public class NegocioException extends Exception {

    /**
     * Construye una nueva excepción de negocio con un mensaje descriptivo.
     *
     * @param mensaje Descripción del error de validación o regla violada.
     */
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}