package modelo;

import excepciones.NegocioException;

/**
 * Representa una cuenta de ahorros sin comisión por retiro, pero con tasa de interés anual.
 *
 * @author abbyd
 */
public class CuentaAhorro extends Cuenta {

    private final double tasaInteresAnual;

    /**
     * Crea una cuenta de ahorros.
     *
     * @param numeroCuenta Número de cuenta.
     * @param saldoInicial Monto de apertura.
     * @param cedulaAsociado Cédula del titular.
     * @param tasaInteresAnual Porcentaje de interés anual (ej. 0.03 para 3%).
     * @throws NegocioException Si el saldo inicial es inválido.
     */
    public CuentaAhorro(String numeroCuenta, double saldoInicial, String cedulaAsociado, double tasaInteresAnual) throws NegocioException {
        super(numeroCuenta, saldoInicial, cedulaAsociado);
        this.tasaInteresAnual = tasaInteresAnual;
    }

    @Override
    public void retirar(double monto) throws NegocioException {
        if (monto <= 0) {
            throw new NegocioException("El monto a retirar debe ser mayor a cero.");
        }
        if (monto > this.saldo) {
            throw new NegocioException("Fondos insuficientes en Cuenta de Ahorro.");
        }
        this.saldo -= monto;
    }

    @Override
    public String getTipoCuenta() {
        return "Ahorro";
    }

    public double getTasaInteresAnual() {
        return tasaInteresAnual;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" (Interés: %.1f%%)", tasaInteresAnual * 100);
    }
}