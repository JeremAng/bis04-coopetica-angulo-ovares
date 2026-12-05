package persistencia;

import excepciones.NegocioException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Cuenta;
import modelo.CuentaAhorro;
import modelo.CuentaCorriente;
import modelo.Cuota;
import modelo.Prestamo;

/**
 * Administra la lectura y escritura de cuentas, préstamos y cuotas en archivos .txt
 * dentro de datos/ sin modificar la persistencia del Módulo A.
 *
 * @author abbyd
 */
public class PersistenciaFinanciera {

    private static final String CARPETA_DATOS = "datos";
    private static final String ARCHIVO_CUENTAS = CARPETA_DATOS + File.separator + "cuentas.txt";
    private static final String ARCHIVO_PRESTAMOS = CARPETA_DATOS + File.separator + "prestamos.txt";
    private static final String ARCHIVO_CUOTAS = CARPETA_DATOS + File.separator + "cuotas.txt";
    private static final String SEPARADOR = "|";
    
    public PersistenciaFinanciera() {
        File carpeta = new File(CARPETA_DATOS);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }

    public void guardarCuentas(List<Cuenta> cuentas) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_CUENTAS))) {
            for (Cuenta c : cuentas) {
                double extra = 0.0;
                if (c instanceof CuentaAhorro) {
                    extra = ((CuentaAhorro) c).getTasaInteresAnual();
                } else if (c instanceof CuentaCorriente) {
                    extra = ((CuentaCorriente) c).getComisionRetiro();
                }
                writer.write(
                        c.getTipoCuenta() + SEPARADOR
                        + c.getNumeroCuenta() + SEPARADOR
                        + c.getSaldo() + SEPARADOR
                        + c.getCedulaAsociado() + SEPARADOR
                        + extra
                );
                writer.newLine();
            }
        }
    }

    public List<Cuenta> cargarCuentas() throws IOException {
        List<Cuenta> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_CUENTAS);
        if (!archivo.exists()) {
            return lista;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split("\\|");
                if (partes.length == 5) {
                    String tipo = partes[0];
                    String numero = partes[1];
                    double saldo = Double.parseDouble(partes[2]);
                    String cedula = partes[3];
                    double extra = Double.parseDouble(partes[4]);
                    try {
                        if ("Ahorro".equalsIgnoreCase(tipo)) {
                            lista.add(new CuentaAhorro(numero, saldo, cedula, extra));
                        } else if ("Corriente".equalsIgnoreCase(tipo)) {
                            lista.add(new CuentaCorriente(numero, saldo, cedula, extra));
                        }
                    } catch (NegocioException ex) {
                        System.err.println("Cuenta omitida al cargar: " + ex.getMessage());
                    }
                }
            }
        }
        return lista;
    }

    public void guardarPrestamos(List<Prestamo> prestamos) throws IOException {
        try (BufferedWriter wPrestamos = new BufferedWriter(new FileWriter(ARCHIVO_PRESTAMOS));
             BufferedWriter wCuotas = new BufferedWriter(new FileWriter(ARCHIVO_CUOTAS))) {
            for (Prestamo p : prestamos) {
                wPrestamos.write(
                        p.getIdPrestamo() + SEPARADOR
                        + p.getCedulaAsociado() + SEPARADOR
                        + p.getMontoPrincipal() + SEPARADOR
                        + p.getPlazoMeses() + SEPARADOR
                        + p.getNombrePolitica() + SEPARADOR
                        + p.isActivo()
                );
                wPrestamos.newLine();

                for (Cuota c : p.getCuotas()) {
                    wCuotas.write(
                            p.getIdPrestamo() + SEPARADOR
                            + c.getNumero() + SEPARADOR
                            + c.getMonto() + SEPARADOR
                            + c.getFechaVencimiento().toString() + SEPARADOR
                            + c.getEstado()
                    );
                    wCuotas.newLine();
                }
            }
        }
    }

    public List<Prestamo> cargarPrestamos() throws IOException {
        List<Prestamo> lista = new ArrayList<>();
        File archivoPrestamos = new File(ARCHIVO_PRESTAMOS);
        if (!archivoPrestamos.exists()) {
            return lista;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivoPrestamos))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split("\\|");
                if (partes.length == 6) {
                    lista.add(new Prestamo(
                            partes[0],
                            partes[1],
                            Double.parseDouble(partes[2]),
                            Integer.parseInt(partes[3]),
                            partes[4],
                            Boolean.parseBoolean(partes[5])
                    ));
                }
            }
        }

        File archivoCuotas = new File(ARCHIVO_CUOTAS);
        if (archivoCuotas.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(archivoCuotas))) {
                String linea;
                while ((linea = reader.readLine()) != null) {
                    if (linea.isBlank()) {
                        continue;
                    }
                    String[] partes = linea.split("\\|");
                    if (partes.length == 5) {
                        String idPrestamo = partes[0];
                        int numero = Integer.parseInt(partes[1]);
                        double monto = Double.parseDouble(partes[2]);
                        LocalDate fecha = LocalDate.parse(partes[3]);
                        String estado = partes[4];

                        for (Prestamo p : lista) {
                            if (p.getIdPrestamo().equalsIgnoreCase(idPrestamo)) {
                                Cuota cuota = new Cuota(numero, monto, fecha);
                                cuota.setEstado(estado);
                                p.getCuotas().add(cuota);
                                break;
                            }
                        }
                    }
                }
            }
        }
        return lista;
    }
}