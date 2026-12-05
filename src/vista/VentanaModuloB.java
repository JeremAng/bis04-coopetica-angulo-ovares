package vista;

import estrategia.InteresEstandar;
import estrategia.InteresPreferencial;
import estrategia.PoliticaInteres;
import excepciones.NegocioException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import modelo.Cuenta;
import modelo.Cuota;
import modelo.Prestamo;
import servicio.ServicioFinanciero;

/**
 * Interfaz gráfica editorial moderna del Módulo B (Cuentas, Préstamos, Cuotas y Reporte 2).
 *
 * @author abbyd
 */
public class VentanaModuloB extends JFrame {

    // Paleta Editorial Minimalista
    private static final Color BG_APP = new Color(244, 243, 239);       // #F4F3EF Marfil cálido
    private static final Color BG_CARD = Color.WHITE;                   // #FFFFFF Tarjetas limpias
    private static final Color BG_DARK = new Color(17, 17, 17);         // #111111 Carbón editorial
    private static final Color BG_SIDEBAR = new Color(24, 24, 24);      // #181818 Panel lateral
    private static final Color BORDER_SUBTLE = new Color(220, 218, 211);// #DCDAD3 Borde fino
    private static final Color TEXT_PRIMARY = new Color(17, 17, 17);
    private static final Color TEXT_MUTED = new Color(115, 115, 110);
    private static final Color ACCENT_GREEN = new Color(26, 94, 58);    // #1A5E3A Verde banca
    private static final Color ACCENT_RED = new Color(158, 42, 43);     // #9E2A2B Rojo sobrio
    private static final Color ROW_ALT = new Color(250, 249, 246);
    private static final Color ROW_SEL = new Color(232, 238, 234);

    private static final Font FONT_BRAND = new Font("SansSerif", Font.BOLD, 18);
    private static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 14);
    private static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 12);
    private static final Font FONT_INPUT = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_KPI_VAL = new Font("SansSerif", Font.BOLD, 20);
    private static final Font FONT_KPI_TITLE = new Font("SansSerif", Font.PLAIN, 11);

    private final ServicioFinanciero servicio;
    private final CardLayout cardLayout;
    private final JPanel panelContenido;
    private final List<JButton> botonesNav = new ArrayList<>();

    // KPIs superiores
    private JLabel lblKpiCuentasCount;
    private JLabel lblKpiCuentasSaldo;
    private JLabel lblKpiPrestamosActivos;
    private JLabel lblKpiCapitalColocado;

    // Cuentas
    private JComboBox<String> cmbTipoCuenta;
    private JTextField txtNumeroCuenta;
    private JTextField txtCedulaCuenta;
    private JTextField txtSaldoInicialCuenta;
    private JTextField txtExtraCuenta;
    private JLabel lblExtraCuenta;
    private JTextField txtNumeroCuentaMov;
    private JTextField txtMontoMovCuenta;
    private DefaultTableModel modeloTablaCuentas;

    // Préstamos
    private JTextField txtIdPrestamo;
    private JTextField txtCedulaPrestamo;
    private JTextField txtMontoPrestamo;
    private JTextField txtPlazoPrestamo;
    private JComboBox<String> cmbPoliticaPrestamo;
    private JTextField txtIdPrestamoGestion;
    private JTextField txtNumeroCuotaPagar;
    private DefaultTableModel modeloTablaPrestamos;
    private DefaultTableModel modeloTablaCuotas;

    // Reporte
    private JTextArea txtAreaReporte;

    public VentanaModuloB() {
        this.servicio = new ServicioFinanciero();
        try {
            this.servicio.cargarDesdeArchivos();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error cargando datos financieros:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        setTitle("CoopeTica R.L. — Módulo B | Servicios Financieros");
        setSize(1120, 700);
        setMinimumSize(new Dimension(980, 620));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_APP);
        setLayout(new BorderLayout());

        // 1. Barra lateral editorial
        add(crearSidebar(), BorderLayout.WEST);

        // 2. Contenedor derecho (Header + KPIs + Vistas dinámicas)
        JPanel areaDerecha = new JPanel(new BorderLayout(0, 14));
        areaDerecha.setBackground(BG_APP);
        areaDerecha.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel bloqueSuperior = new JPanel(new BorderLayout(0, 14));
        bloqueSuperior.setOpaque(false);
        bloqueSuperior.add(crearHeader(), BorderLayout.NORTH);
        bloqueSuperior.add(crearPanelKpis(), BorderLayout.CENTER);

        areaDerecha.add(bloqueSuperior, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setOpaque(false);
        panelContenido.add(crearPanelCuentas(), "CUENTAS");
        panelContenido.add(crearPanelPrestamos(), "PRESTAMOS");
        panelContenido.add(crearPanelReporte(), "REPORTE");

        areaDerecha.add(panelContenido, BorderLayout.CENTER);
        add(areaDerecha, BorderLayout.CENTER);

        refrescarTodo();
    }

    // ==================== SIDEBAR Y HEADER ====================

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        JLabel lblMarca = new JLabel("COOPETICA R.L.");
        lblMarca.setForeground(Color.WHITE);
        lblMarca.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblMarca.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblModulo = new JLabel("MÓDULO B · FINANZAS");
        lblModulo.setForeground(new Color(160, 160, 155));
        lblModulo.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblModulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblMarca);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(lblModulo);
        sidebar.add(Box.createVerticalStrut(28));

        JButton btnCuentas = crearBotonSidebar("  Cuentas de Asociados", "CUENTAS", true);
        JButton btnPrestamos = crearBotonSidebar("  Préstamos y Cuotas", "PRESTAMOS", false);
        JButton btnReporte = crearBotonSidebar("  Reporte 2 · Activos", "REPORTE", false);

        sidebar.add(btnCuentas);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnPrestamos);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnReporte);

        sidebar.add(Box.createVerticalGlue());

        JLabel lblPie = new JLabel("<html><span style='color:#8A8A85;font-size:10px;'>Persistencia activa:<br>datos/*.txt</span></html>");
        lblPie.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblPie);

        return sidebar;
    }

    private JButton crearBotonSidebar(String texto, String vistaDestino, boolean activoInicial) {
        JButton btn = new JButton(texto);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(193, 40));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        aplicarEstiloBotonNav(btn, activoInicial);
        botonesNav.add(btn);

        btn.addActionListener(e -> {
            for (JButton b : botonesNav) {
                aplicarEstiloBotonNav(b, b == btn);
            }
            cardLayout.show(panelContenido, vistaDestino);
            refrescarTodo();
        });
        return btn;
    }

    private void aplicarEstiloBotonNav(JButton btn, boolean activo) {
        if (activo) {
            btn.setBackground(Color.WHITE);
            btn.setForeground(BG_DARK);
        } else {
            btn.setBackground(new Color(38, 38, 38));
            btn.setForeground(new Color(220, 220, 215));
        }
    }

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Gestión Financiera & Cartera");
        titulo.setFont(FONT_BRAND);
        titulo.setForeground(TEXT_PRIMARY);

        JLabel subtitulo = new JLabel("Administración de cuentas de ahorro/corriente, otorgamiento de créditos y amortización por cuotas");
        subtitulo.setFont(FONT_SUBTITLE);
        subtitulo.setForeground(TEXT_MUTED);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(3));
        textos.add(subtitulo);

        header.add(textos, BorderLayout.WEST);
        return header;
    }

    private JPanel crearPanelKpis() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);

        lblKpiCuentasCount = new JLabel("0");
        lblKpiCuentasSaldo = new JLabel("₡ 0.00");
        lblKpiPrestamosActivos = new JLabel("0");
        lblKpiCapitalColocado = new JLabel("₡ 0.00");

        grid.add(crearTarjetaKpi("CUENTAS REGISTRADAS", lblKpiCuentasCount, BG_DARK));
        grid.add(crearTarjetaKpi("SALDO TOTAL EN CUENTAS", lblKpiCuentasSaldo, ACCENT_GREEN));
        grid.add(crearTarjetaKpi("PRÉSTAMOS ACTIVOS", lblKpiPrestamosActivos, BG_DARK));
        grid.add(crearTarjetaKpi("CAPITAL COLOCADO", lblKpiCapitalColocado, ACCENT_GREEN));

        return grid;
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor, Color acentoSuperior) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
                new CompoundBorder(
                        new MatteBorder(3, 0, 0, 0, acentoSuperior),
                        new LineBorder(BORDER_SUBTLE, 1)
                ),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(FONT_KPI_TITLE);
        lblTit.setForeground(TEXT_MUTED);

        lblValor.setFont(FONT_KPI_VAL);
        lblValor.setForeground(TEXT_PRIMARY);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    // ==================== VISTA 1: CUENTAS ====================

    private JPanel crearPanelCuentas() {
        JPanel principal = new JPanel(new BorderLayout(0, 14));
        principal.setOpaque(false);

        JPanel arriba = new JPanel(new GridLayout(1, 2, 14, 0));
        arriba.setOpaque(false);

        // Tarjeta Apertura
        JPanel pApertura = crearTarjetaSeccion("Apertura de Nueva Cuenta");
        JPanel formAp = new JPanel(new GridBagLayout());
        formAp.setOpaque(false);
        GridBagConstraints gbc = crearGbc();

        cmbTipoCuenta = new JComboBox<>(new String[]{"Ahorro", "Corriente"});
        estilizarCombo(cmbTipoCuenta);
        txtNumeroCuenta = crearInput("");
        txtCedulaCuenta = crearInput("");
        txtSaldoInicialCuenta = crearInput("");
        txtExtraCuenta = crearInput("0.03");
        lblExtraCuenta = crearLabel("Tasa Anual (ej. 0.03):");

        cmbTipoCuenta.addActionListener(e -> {
            if ("Ahorro".equals(cmbTipoCuenta.getSelectedItem())) {
                lblExtraCuenta.setText("Tasa Anual (ej. 0.03):");
                txtExtraCuenta.setText("0.03");
            } else {
                lblExtraCuenta.setText("Comisión Retiro (₡):");
                txtExtraCuenta.setText("500");
            }
        });

        agregarFilaForm(formAp, gbc, 0, crearLabel("Tipo de Cuenta:"), cmbTipoCuenta);
        agregarFilaForm(formAp, gbc, 1, crearLabel("Número de Cuenta:"), txtNumeroCuenta);
        agregarFilaForm(formAp, gbc, 2, crearLabel("Cédula Asociado:"), txtCedulaCuenta);
        agregarFilaForm(formAp, gbc, 3, crearLabel("Saldo Inicial (₡):"), txtSaldoInicialCuenta);
        agregarFilaForm(formAp, gbc, 4, lblExtraCuenta, txtExtraCuenta);

        JButton btnAbrir = crearBotonPrimario("Abrir Cuenta", BG_DARK);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.insets = new Insets(10, 0, 0, 0);
        formAp.add(btnAbrir, gbc);
        pApertura.add(formAp, BorderLayout.CENTER);

        // Tarjeta Movimientos
        JPanel pMov = crearTarjetaSeccion("Depósitos y Retiros en Cuenta");
        JPanel formMov = new JPanel(new GridBagLayout());
        formMov.setOpaque(false);
        GridBagConstraints gbcM = crearGbc();

        txtNumeroCuentaMov = crearInput("");
        txtMontoMovCuenta = crearInput("");

        agregarFilaForm(formMov, gbcM, 0, crearLabel("Número de Cuenta:"), txtNumeroCuentaMov);
        agregarFilaForm(formMov, gbcM, 1, crearLabel("Monto de Operación (₡):"), txtMontoMovCuenta);

        JPanel pBotonesMov = new JPanel(new GridLayout(1, 2, 10, 0));
        pBotonesMov.setOpaque(false);
        JButton btnDep = crearBotonPrimario("Depositar", ACCENT_GREEN);
        JButton btnRet = crearBotonSecundario("Retirar");
        pBotonesMov.add(btnDep);
        pBotonesMov.add(btnRet);

        gbcM.gridx = 0; gbcM.gridy = 2; gbcM.gridwidth = 2; gbcM.insets = new Insets(14, 0, 0, 0);
        formMov.add(pBotonesMov, gbcM);

        JLabel lblTip = new JLabel("<html><span style='color:#73736E;font-size:11px;'>Tip: Haz clic sobre una cuenta en la tabla inferior para seleccionarla automáticamente.</span></html>");
        gbcM.gridy = 3; gbcM.insets = new Insets(14, 0, 0, 0);
        formMov.add(lblTip, gbcM);

        pMov.add(formMov, BorderLayout.NORTH);

        arriba.add(pApertura);
        arriba.add(pMov);
        principal.add(arriba, BorderLayout.NORTH);

        // Tabla de Cuentas
        JPanel pTablaCard = crearTarjetaSeccion("Cuentas Activas Registradas");
        modeloTablaCuentas = new DefaultTableModel(new Object[]{"N° Cuenta", "Tipo", "Cédula Titular", "Saldo Actual (₡)", "Condiciones"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = crearTablaEstilizada(modeloTablaCuentas);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1) {
                txtNumeroCuentaMov.setText(modeloTablaCuentas.getValueAt(tabla.getSelectedRow(), 0).toString());
            }
        });
        pTablaCard.add(crearScrollTabla(tabla), BorderLayout.CENTER);
        principal.add(pTablaCard, BorderLayout.CENTER);

        btnAbrir.addActionListener(e -> {
            try {
                String cedula = txtCedulaCuenta.getText().trim();
                if (cedula.isEmpty()) {
                    throw new NegocioException("Debe ingresar la cédula del asociado titular.");
                }
                String tipo = (String) cmbTipoCuenta.getSelectedItem();
                String num = txtNumeroCuenta.getText().trim();
                double saldo = Double.parseDouble(txtSaldoInicialCuenta.getText().trim());
                double extra = Double.parseDouble(txtExtraCuenta.getText().trim());

                if ("Ahorro".equals(tipo)) {
                    servicio.abrirCuentaAhorro(num, saldo, cedula, extra);
                } else {
                    servicio.abrirCuentaCorriente(num, saldo, cedula, extra);
                }
                servicio.guardarEnArchivos();
                refrescarTodo();
                txtNumeroCuenta.setText("");
                txtCedulaCuenta.setText("");
                txtSaldoInicialCuenta.setText("");
                mostrarMensaje("Cuenta " + num + " abierta correctamente.", false);
            } catch (NumberFormatException ex) {
                mostrarMensaje("Ingrese valores numéricos válidos para saldo y tasa/comisión.", true);
            } catch (Exception ex) {
                mostrarMensaje(ex.getMessage(), true);
            }
        });

        btnDep.addActionListener(e -> moverCuenta(true));
        btnRet.addActionListener(e -> moverCuenta(false));

        return principal;
    }

    private void moverCuenta(boolean esDeposito) {
        try {
            String num = txtNumeroCuentaMov.getText().trim();
            double monto = Double.parseDouble(txtMontoMovCuenta.getText().trim());
            if (esDeposito) {
                servicio.depositar(num, monto);
            } else {
                servicio.retirar(num, monto);
            }
            servicio.guardarEnArchivos();
            refrescarTodo();
            txtMontoMovCuenta.setText("");
            mostrarMensaje(esDeposito ? "Depósito aplicado a la cuenta " + num + "." : "Retiro aplicado a la cuenta " + num + ".", false);
        } catch (NumberFormatException ex) {
            mostrarMensaje("Ingrese un monto numérico válido.", true);
        } catch (Exception ex) {
            mostrarMensaje(ex.getMessage(), true);
        }
    }

    // ==================== VISTA 2: PRÉSTAMOS Y CUOTAS ====================

    private JPanel crearPanelPrestamos() {
        JPanel principal = new JPanel(new BorderLayout(0, 14));
        principal.setOpaque(false);

        JPanel arriba = new JPanel(new GridLayout(1, 2, 14, 0));
        arriba.setOpaque(false);

        // Tarjeta Solicitud
        JPanel pSol = crearTarjetaSeccion("Otorgar Nuevo Préstamo");
        JPanel formSol = new JPanel(new GridBagLayout());
        formSol.setOpaque(false);
        GridBagConstraints gbc = crearGbc();

        txtIdPrestamo = crearInput("");
        txtCedulaPrestamo = crearInput("");
        txtMontoPrestamo = crearInput("");
        txtPlazoPrestamo = crearInput("");
        cmbPoliticaPrestamo = new JComboBox<>(new String[]{"ESTANDAR", "PREFERENCIAL"});
        estilizarCombo(cmbPoliticaPrestamo);

        agregarFilaForm(formSol, gbc, 0, crearLabel("ID Préstamo:"), txtIdPrestamo);
        agregarFilaForm(formSol, gbc, 1, crearLabel("Cédula Asociado:"), txtCedulaPrestamo);
        agregarFilaForm(formSol, gbc, 2, crearLabel("Monto Principal (₡):"), txtMontoPrestamo);
        agregarFilaForm(formSol, gbc, 3, crearLabel("Plazo (meses):"), txtPlazoPrestamo);
        agregarFilaForm(formSol, gbc, 4, crearLabel("Política Interés:"), cmbPoliticaPrestamo);

        JButton btnSolicitar = crearBotonPrimario("Otorgar Préstamo", BG_DARK);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.insets = new Insets(10, 0, 0, 0);
        formSol.add(btnSolicitar, gbc);
        pSol.add(formSol, BorderLayout.CENTER);

        // Tarjeta Gestión
        JPanel pGes = crearTarjetaSeccion("Amortización de Cuotas y Anulación");
        JPanel formGes = new JPanel(new GridBagLayout());
        formGes.setOpaque(false);
        GridBagConstraints gbcG = crearGbc();

        txtIdPrestamoGestion = crearInput("");
        txtNumeroCuotaPagar = crearInput("1");

        agregarFilaForm(formGes, gbcG, 0, crearLabel("ID Préstamo:"), txtIdPrestamoGestion);
        agregarFilaForm(formGes, gbcG, 1, crearLabel("Número de Cuota:"), txtNumeroCuotaPagar);

        JPanel pBtn = new JPanel(new GridLayout(1, 2, 10, 0));
        pBtn.setOpaque(false);
        JButton btnPagar = crearBotonPrimario("Pagar Cuota", ACCENT_GREEN);
        JButton btnAnular = crearBotonPrimario("Anular Préstamo", ACCENT_RED);
        pBtn.add(btnPagar);
        pBtn.add(btnAnular);

        gbcG.gridx = 0; gbcG.gridy = 2; gbcG.gridwidth = 2; gbcG.insets = new Insets(14, 0, 0, 0);
        formGes.add(pBtn, gbcG);

        JLabel lblNotaCascada = new JLabel("<html><span style='color:#73736E;font-size:11px;'>Nota: Anular un préstamo cancela en cascada todas sus cuotas en estado PENDIENTE.</span></html>");
        gbcG.gridy = 3; gbcG.insets = new Insets(14, 0, 0, 0);
        formGes.add(lblNotaCascada, gbcG);

        pGes.add(formGes, BorderLayout.NORTH);

        arriba.add(pSol);
        arriba.add(pGes);
        principal.add(arriba, BorderLayout.NORTH);

        // Tablas inferiores divididas
        JPanel pTablas = new JPanel(new GridLayout(1, 2, 14, 0));
        pTablas.setOpaque(false);

        JPanel cardPrestamos = crearTarjetaSeccion("Préstamos Registrados");
        modeloTablaPrestamos = new DefaultTableModel(new Object[]{"ID", "Cédula", "Principal (₡)", "Plazo", "Política", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tPrestamos = crearTablaEstilizada(modeloTablaPrestamos);
        tPrestamos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tPrestamos.getSelectedRow() != -1) {
                String id = modeloTablaPrestamos.getValueAt(tPrestamos.getSelectedRow(), 0).toString();
                txtIdPrestamoGestion.setText(id);
                cargarCuotas(id);
            }
        });
        cardPrestamos.add(crearScrollTabla(tPrestamos), BorderLayout.CENTER);

        JPanel cardCuotas = crearTarjetaSeccion("Plan de Cuotas (Composición)");
        modeloTablaCuotas = new DefaultTableModel(new Object[]{"Cuota #", "Monto (₡)", "Vencimiento", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tCuotas = crearTablaEstilizada(modeloTablaCuotas);
        tCuotas.getColumnModel().getColumn(3).setCellRenderer(new EstadoCuotaRenderer());
        cardCuotas.add(crearScrollTabla(tCuotas), BorderLayout.CENTER);

        pTablas.add(cardPrestamos);
        pTablas.add(cardCuotas);
        principal.add(pTablas, BorderLayout.CENTER);

        btnSolicitar.addActionListener(e -> {
            try {
                String cedula = txtCedulaPrestamo.getText().trim();
                if (cedula.isEmpty()) {
                    throw new NegocioException("Debe ingresar la cédula del asociado solicitante.");
                }
                String id = txtIdPrestamo.getText().trim();
                double monto = Double.parseDouble(txtMontoPrestamo.getText().trim());
                int plazo = Integer.parseInt(txtPlazoPrestamo.getText().trim());
                PoliticaInteres pol = "PREFERENCIAL".equals(cmbPoliticaPrestamo.getSelectedItem())
                        ? new InteresPreferencial() : new InteresEstandar();

                servicio.solicitarPrestamo(id, cedula, monto, plazo, pol);
                servicio.guardarEnArchivos();
                refrescarTodo();
                cargarCuotas(id);
                txtIdPrestamoGestion.setText(id);
                txtIdPrestamo.setText("");
                txtCedulaPrestamo.setText("");
                txtMontoPrestamo.setText("");
                txtPlazoPrestamo.setText("");
                mostrarMensaje("Préstamo " + id + " otorgado con " + plazo + " cuotas generadas.", false);
            } catch (NumberFormatException ex) {
                mostrarMensaje("Monto y plazo deben ser valores numéricos válidos.", true);
            } catch (Exception ex) {
                mostrarMensaje(ex.getMessage(), true);
            }
        });

        btnPagar.addActionListener(e -> {
            try {
                String id = txtIdPrestamoGestion.getText().trim();
                int num = Integer.parseInt(txtNumeroCuotaPagar.getText().trim());
                servicio.pagarCuotaPrestamo(id, num);
                servicio.guardarEnArchivos();
                refrescarTodo();
                cargarCuotas(id);
                mostrarMensaje("Cuota #" + num + " pagada correctamente.", false);
            } catch (NumberFormatException ex) {
                mostrarMensaje("Ingrese un número de cuota válido.", true);
            } catch (Exception ex) {
                mostrarMensaje(ex.getMessage(), true);
            }
        });

        btnAnular.addActionListener(e -> {
            try {
                String id = txtIdPrestamoGestion.getText().trim();
                servicio.anularPrestamo(id);
                servicio.guardarEnArchivos();
                refrescarTodo();
                cargarCuotas(id);
                mostrarMensaje("Préstamo " + id + " y sus cuotas pendientes fueron anulados.", false);
            } catch (Exception ex) {
                mostrarMensaje(ex.getMessage(), true);
            }
        });

        return principal;
    }

    // ==================== VISTA 3: REPORTE 2 ====================

    private JPanel crearPanelReporte() {
        JPanel card = crearTarjetaSeccion("Reporte 2 — Cartera de Préstamos Activos");

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barra.setOpaque(false);
        barra.setBorder(new EmptyBorder(0, 0, 10, 0));
        JButton btnRefrescar = crearBotonPrimario("Actualizar Reporte", BG_DARK);
        btnRefrescar.addActionListener(e -> refrescarTodo());
        barra.add(btnRefrescar);
        card.add(barra, BorderLayout.NORTH);

        txtAreaReporte = new JTextArea();
        txtAreaReporte.setEditable(false);
        txtAreaReporte.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtAreaReporte.setBackground(new Color(250, 249, 246));
        txtAreaReporte.setForeground(TEXT_PRIMARY);
        txtAreaReporte.setBorder(new EmptyBorder(14, 16, 14, 16));

        JScrollPane scroll = new JScrollPane(txtAreaReporte);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE, 1));
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    // ==================== ACTUALIZACIÓN DE DATOS Y KPIs ====================

    private void refrescarTodo() {
        List<Cuenta> cuentas = servicio.getListaCuentas();
        double sumaSaldos = 0.0;
        modeloTablaCuentas.setRowCount(0);
        for (Cuenta c : cuentas) {
            sumaSaldos += c.getSaldo();
            modeloTablaCuentas.addRow(new Object[]{
                c.getNumeroCuenta(),
                c.getTipoCuenta(),
                c.getCedulaAsociado(),
                String.format("₡ %,.2f", c.getSaldo()),
                c.toString()
            });
        }

        List<Prestamo> prestamos = servicio.getListaPrestamos();
        int activos = 0;
        double capitalColocado = 0.0;
        modeloTablaPrestamos.setRowCount(0);
        for (Prestamo p : prestamos) {
            if (p.isActivo()) {
                activos++;
                capitalColocado += p.getMontoPrincipal();
            }
            modeloTablaPrestamos.addRow(new Object[]{
                p.getIdPrestamo(),
                p.getCedulaAsociado(),
                String.format("₡ %,.2f", p.getMontoPrincipal()),
                p.getPlazoMeses() + " m",
                p.getNombrePolitica(),
                p.isActivo() ? "ACTIVO" : "CERRADO"
            });
        }

        lblKpiCuentasCount.setText(String.valueOf(cuentas.size()));
        lblKpiCuentasSaldo.setText(String.format("₡ %,.2f", sumaSaldos));
        lblKpiPrestamosActivos.setText(String.valueOf(activos));
        lblKpiCapitalColocado.setText(String.format("₡ %,.2f", capitalColocado));

        if (txtAreaReporte != null) {
            txtAreaReporte.setText(servicio.generarReportePrestamosActivos());
        }
    }

    private void cargarCuotas(String idPrestamo) {
        modeloTablaCuotas.setRowCount(0);
        try {
            Prestamo p = servicio.buscarPrestamo(idPrestamo);
            for (Cuota c : p.getCuotas()) {
                modeloTablaCuotas.addRow(new Object[]{
                    "Cuota #" + c.getNumero(),
                    String.format("₡ %,.2f", c.getMonto()),
                    c.getFechaVencimiento(),
                    c.getEstado()
                });
            }
        } catch (NegocioException ignored) {
        }
    }

    // ==================== HELPERS DE DISEÑO EDITORIAL ====================

    private JPanel crearTarjetaSeccion(String titulo) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FONT_SECTION);
        lblTitulo.setForeground(TEXT_PRIMARY);
        lblTitulo.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                new EmptyBorder(0, 0, 8, 0)
        ));

        card.add(lblTitulo, BorderLayout.NORTH);
        return card;
    }

    private GridBagConstraints crearGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private void agregarFilaForm(JPanel panel, GridBagConstraints gbc, int fila, JLabel label, JComponent campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.35;
        gbc.insets = new Insets(4, 0, 4, 10);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(4, 0, 4, 0);
        panel.add(campo, gbc);
    }

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private JTextField crearInput(String valorInicial) {
        JTextField txt = new JTextField(valorInicial);
        txt.setFont(FONT_INPUT);
        txt.setForeground(TEXT_PRIMARY);
        txt.setBackground(Color.WHITE);
        txt.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return txt;
    }

    private void estilizarCombo(JComboBox<String> cmb) {
        cmb.setFont(FONT_INPUT);
        cmb.setBackground(Color.WHITE);
        cmb.setForeground(TEXT_PRIMARY);
    }

    private JButton crearBotonPrimario(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(BG_APP);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTable crearTablaEstilizada(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.setRowHeight(28);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(BORDER_SUBTLE);
        tabla.setSelectionBackground(ROW_SEL);
        tabla.setSelectionForeground(TEXT_PRIMARY);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setBackground(BG_DARK);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 30));

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        });
        return tabla;
    }

    private JScrollPane crearScrollTabla(JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private void mostrarMensaje(String msg, boolean esError) {
        JOptionPane.showMessageDialog(this, msg,
                esError ? "Validación · CoopeTica R.L." : "Operación Exitosa",
                esError ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    // Renderer para resaltar el estado de cada cuota
    private static class EstadoCuotaRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            setFont(new Font("SansSerif", Font.BOLD, 11));
            String estado = value != null ? value.toString() : "";
            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
            }
            if ("PAGADA".equals(estado)) {
                c.setForeground(ACCENT_GREEN);
            } else if ("ANULADA".equals(estado)) {
                c.setForeground(ACCENT_RED);
            } else {
                c.setForeground(new Color(180, 110, 0));
            }
            return c;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new VentanaModuloB().setVisible(true));
    }
}