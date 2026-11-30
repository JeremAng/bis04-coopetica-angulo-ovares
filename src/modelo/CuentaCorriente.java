package modelo;

import excepciones.NegocioException;

/**
 * Representa una cuenta corriente que cobra una comisión fija por cada retiro realizado.
 *
 * @author abbyd
 */
public class CuentaCorriente extends Cuenta {

    private final double comisionRetiro;

    /**
     * Crea una cuenta corriente.
     *
     * @param numeroCuenta Número de cuenta.
     * @param saldoInicial Monto de apertura.
     * @param cedulaAsociado Cédula del titular.
     * @param comisionRetiro Monto fijo cobrado por cada transacción de retiro.
     * @throws NegocioException Si el saldo inicial es inválido.
     */
    public CuentaCorriente(String numeroCuenta, double saldoInicial, String cedulaAsociado, double comisionRetiro) throws NegocioException {
        super(numeroCuenta, saldoInicial, cedulaAsociado);
        this.comisionRetiro = comisionRetiro;
    }

    @Override
    public void retirar(double monto) throws NegocioException {
        if (monto <= 0) {
            throw new NegocioException("El monto a retirar debe ser mayor a cero.");
        }
        double totalDebitar = monto + comisionRetiro;
        if (totalDebitar > this.saldo) {
            throw new NegocioException("Fondos insuficientes para cubrir el retiro más la comisión de ₡" + comisionRetiro);
        }
        this.saldo -= totalDebitar;
    }

    @Override
    public String getTipoCuenta() {
        return "Corriente";
    }

    public double getComisionRetiro() {
        return comisionRetiro;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" (Comisión retiro: ₡%.2f)", comisionRetiro);
    }
}