package estrategia;

/**
 * Implementación preferencial de interés simple (0.8% mensual) para asociados con buen historial.
 * Fórmula: Total = Principal + (Principal * 0.008 * plazoMeses).
 *
 * @author abbyd
 */
public class InteresPreferencial implements PoliticaInteres {

    private static final double TASA_MENSUAL = 0.008;

    @Override
    public double calcularMontoTotal(double montoPrincipal, int plazoMeses) {
        return montoPrincipal + (montoPrincipal * TASA_MENSUAL * plazoMeses);
    }

    @Override
    public String getNombrePolitica() {
        return "Preferencial (0.8% mensual)";
    }
}