package estrategia;

/**
 * Interfaz que define el contrato para las políticas de cálculo de interés
 * aplicadas a los préstamos de la cooperativa (Patrón Estrategia).
 *
 * @author abbyd
 */
public interface PoliticaInteres {

    /**
     * Calcula el monto total a pagar (capital más intereses) según el plazo.
     *
     * @param montoPrincipal Monto solicitado por el asociado.
     * @param plazoMeses Cantidad de meses del préstamo.
     * @return Monto total a amortizar entre las cuotas.
     */
    double calcularMontoTotal(double montoPrincipal, int plazoMeses);

    /**
     * Obtiene el nombre descriptivo de la política de interés.
     *
     * @return Nombre de la estrategia de interés.
     */
    String getNombrePolitica();
}