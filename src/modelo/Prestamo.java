package modelo;

import estrategia.PoliticaInteres;
import excepciones.NegocioException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Representa un préstamo otorgado a un asociado. Compuesto por una lista de cuotas mensuales.
 *
 * @author abbyd
 */
public class Prestamo {

    private final String idPrestamo;
    private final String cedulaAsociado;
    private final double montoPrincipal;
    private final int plazoMeses;
    private final String nombrePolitica;
    private boolean activo;
    private final List<Cuota> cuotas;

    /**
     * Crea un préstamo y genera automáticamente sus cuotas mensuales según la política de interés.
     *
     * @param idPrestamo Identificador del préstamo.
     * @param cedulaAsociado Cédula del asociado solicitante.
     * @param montoPrincipal Monto solicitado (debe ser mayor a 0).
     * @param plazoMeses Cantidad de meses (debe ser mayor a 0).
     * @param politica Estrategia de interés aplicada.
     * @throws NegocioException Si el monto o el plazo son menores o iguales a cero.
     */
    public Prestamo(String idPrestamo, String cedulaAsociado, double montoPrincipal, int plazoMeses, PoliticaInteres politica) throws NegocioException {
        if (montoPrincipal <= 0 || plazoMeses <= 0) {
            throw new NegocioException("El monto y el plazo del préstamo deben ser mayores a cero.");
        }
        this.idPrestamo = idPrestamo;
        this.cedulaAsociado = cedulaAsociado;
        this.montoPrincipal = montoPrincipal;
        this.plazoMeses = plazoMeses;
        this.nombrePolitica = politica.getNombrePolitica();
        this.activo = true;
        this.cuotas = new ArrayList<>();
        generarCuotas(politica);
    }

    /**
     * Constructor para reconstruir un préstamo desde persistencia en archivo de texto.
     *
     * @param idPrestamo Identificador del préstamo.
     * @param cedulaAsociado Cédula del asociado.
     * @param montoPrincipal Monto original.
     * @param plazoMeses Plazo en meses.
     * @param nombrePolitica Nombre de la política aplicada.
     * @param activo Estado actual del préstamo.
     */
    public Prestamo(String idPrestamo, String cedulaAsociado, double montoPrincipal, int plazoMeses, String nombrePolitica, boolean activo) {
        this.idPrestamo = idPrestamo;
        this.cedulaAsociado = cedulaAsociado;
        this.montoPrincipal = montoPrincipal;
        this.plazoMeses = plazoMeses;
        this.nombrePolitica = nombrePolitica;
        this.activo = activo;
        this.cuotas = new ArrayList<>();
    }

    private void generarCuotas(PoliticaInteres politica) {
        double montoTotal = politica.calcularMontoTotal(montoPrincipal, plazoMeses);
        double montoCuota = montoTotal / plazoMeses;
        LocalDate fechaBase = LocalDate.now();

        for (int i = 1; i <= plazoMeses; i++) {
            cuotas.add(new Cuota(i, montoCuota, fechaBase.plusMonths(i)));
        }
    }

    /**
     * Anula el préstamo y ejecuta la anulación en cascada de todas sus cuotas pendientes.
     *
     * @throws NegocioException Si el préstamo ya se encuentra inactivo/anulado.
     */
    public void anular() throws NegocioException {
        if (!this.activo) {
            throw new NegocioException("El préstamo ya se encuentra inactivo o anulado.");
        }
        this.activo = false;
        Iterator<Cuota> it = cuotas.iterator();
        while (it.hasNext()) {
            it.next().anular();
        }
    }

    /**
     * Busca una cuota por su número y la marca como pagada. Si todas quedan pagadas, cierra el préstamo.
     *
     * @param numeroCuota Número de cuota a pagar.
     * @throws NegocioException Si el préstamo está anulado o la cuota no existe.
     */
    public void pagarCuota(int numeroCuota) throws NegocioException {
        if (!this.activo) {
            throw new NegocioException("No se pueden pagar cuotas de un préstamo anulado o finalizado.");
        }
        Cuota encontrada = null;
        for (Cuota c : cuotas) {
            if (c.getNumero() == numeroCuota) {
                encontrada = c;
                break;
            }
        }
        if (encontrada == null) {
            throw new NegocioException("No existe la cuota #" + numeroCuota + " en este préstamo.");
        }
        encontrada.marcarPagada();
        verificarFinalizacion();
    }

    private void verificarFinalizacion() {
        boolean todasPagadas = true;
        for (Cuota c : cuotas) {
            if ("PENDIENTE".equals(c.getEstado())) {
                todasPagadas = false;
                break;
            }
        }
        if (todasPagadas) {
            this.activo = false;
        }
    }

    public String getIdPrestamo() {
        return idPrestamo;
    }

    public String getCedulaAsociado() {
        return cedulaAsociado;
    }

    public double getMontoPrincipal() {
        return montoPrincipal;
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public String getNombrePolitica() {
        return nombrePolitica;
    }

    public boolean isActivo() {
        return activo;
    }

    public List<Cuota> getCuotas() {
        return cuotas;
    }

    @Override
    public String toString() {
        return String.format("Préstamo %s | Asociado: %s | Monto: ₡%.2f | Plazo: %d meses | %s | Activo: %s",
                idPrestamo, cedulaAsociado, montoPrincipal, plazoMeses, nombrePolitica, activo ? "Sí" : "No");
    }
}