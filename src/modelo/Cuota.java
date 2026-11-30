package modelo;

import excepciones.NegocioException;
import java.time.LocalDate;

/**
 * Representa una cuota mensual perteneciente a un préstamo (relación de composición).
 *
 * @author abbyd
 */
public class Cuota {

    private final int numero;
    private final double monto;
    private final LocalDate fechaVencimiento;
    private String estado; // PENDIENTE, PAGADA, ANULADA

    /**
     * Construye una cuota mensual en estado PENDIENTE.
     *
     * @param numero Número consecutivo de la cuota (1..N).
     * @param monto Monto a pagar en esta cuota.
     * @param fechaVencimiento Fecha límite de pago.
     */
    public Cuota(int numero, double monto, LocalDate fechaVencimiento) {
        this.numero = numero;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = "PENDIENTE";
    }

    /**
     * Marca la cuota como pagada si se encuentra pendiente.
     *
     * @throws NegocioException Si la cuota ya estaba pagada o anulada.
     */
    public void marcarPagada() throws NegocioException {
        if (!"PENDIENTE".equals(this.estado)) {
            throw new NegocioException("Solo se pueden pagar cuotas en estado PENDIENTE. Estado actual: " + this.estado);
        }
        this.estado = "PAGADA";
    }

    /**
     * Cambia el estado de la cuota a ANULADA (usado en anulación en cascada del préstamo).
     */
    public void anular() {
        if ("PENDIENTE".equals(this.estado)) {
            this.estado = "ANULADA";
        }
    }

    public int getNumero() {
        return numero;
    }

    public double getMonto() {
        return monto;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return String.format("Cuota #%d | Monto: ₡%.2f | Vence: %s | Estado: %s",
                numero, monto, fechaVencimiento, estado);
    }
}