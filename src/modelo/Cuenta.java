package modelo;

import excepciones.NegocioException;

/**
 * Clase base abstracta que representa una cuenta financiera de un asociado.
 *
 * @author abbyd
 */
public abstract class Cuenta {

    private final String numeroCuenta;
    protected double saldo;
    private final String cedulaAsociado;

    /**
     * Constructor base para cualquier tipo de cuenta.
     *
     * @param numeroCuenta Identificador único de la cuenta.
     * @param saldoInicial Saldo de apertura (debe ser mayor a 0).
     * @param cedulaAsociado Cédula del asociado propietario.
     * @throws NegocioException Si el saldo inicial es menor o igual a cero.
     */
    public Cuenta(String numeroCuenta, double saldoInicial, String cedulaAsociado) throws NegocioException {
        if (saldoInicial <= 0) {
            throw new NegocioException("El monto de apertura debe ser mayor a cero.");
        }
        this.numeroCuenta = numeroCuenta;
        this.saldo = saldoInicial;
        this.cedulaAsociado = cedulaAsociado;
    }

    /**
     * Deposita un monto positivo en la cuenta.
     *
     * @param monto Cantidad a depositar.
     * @throws NegocioException Si el monto es menor o igual a cero.
     */
    public void depositar(double monto) throws NegocioException {
        if (monto <= 0) {
            throw new NegocioException("El monto a depositar debe ser mayor a cero.");
        }
        this.saldo += monto;
    }

    /**
     * Realiza un retiro de la cuenta aplicando las reglas específicas de cada subclase.
     *
     * @param monto Cantidad a retirar.
     * @throws NegocioException Si el monto es inválido o supera el saldo disponible.
     */
    public abstract void retirar(double monto) throws NegocioException;

    /**
     * Devuelve el tipo de cuenta para identificación y reportes.
     *
     * @return Nombre del tipo de cuenta.
     */
    public abstract String getTipoCuenta();

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public double getSaldo() {
        return saldo;
    }

    public String getCedulaAsociado() {
        return cedulaAsociado;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - Asociado: %s - Saldo: ₡%.2f",
                getTipoCuenta(), numeroCuenta, cedulaAsociado, saldo);
    }
}