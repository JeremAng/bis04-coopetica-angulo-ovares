package estrategia;

/**
 * Implementación estándar de interés simple (1.5% mensual).
 * Fórmula: Total = Principal + (Principal * 0.015 * plazoMeses).
 *
 * @author abbyd
 */
public class InteresEstandar implements PoliticaInteres {

    private static final double TASA_MENSUAL = 0.015;

    @Override
    public double calcularMontoTotal(double montoPrincipal, int plazoMeses) {
        return montoPrincipal + (montoPrincipal * TASA_MENSUAL * plazoMeses);
    }

    @Override
    public String getNombrePolitica() {
        return "Estándar (1.5% mensual)";
    }
}