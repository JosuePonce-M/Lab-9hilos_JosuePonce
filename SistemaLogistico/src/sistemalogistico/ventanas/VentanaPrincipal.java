
package sistemalogistico.ventanas;


import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import sistemalogistico.estructuras.ZonaLogistica;
import sistemalogistico.hilos.CentroControl;
import sistemalogistico.hilos.HiloClasific;
import sistemalogistico.hilos.HiloEmpaquetador;
import sistemalogistico.hilos.HiloRepartidor;
import sistemalogistico.modelo.Paquete;

public class VentanaPrincipal extends JFrame {

    private CentroControl centro = new CentroControl();

    private JProgressBar barraRecepcion = crearBarra();
    private JProgressBar barraAlmacen = crearBarra();
    private JProgressBar barraClasificacion = crearBarra();
    private JProgressBar barraEmpaquetado = crearBarra();
    private JProgressBar barraExpedicion = crearBarra();

    private JTextArea areaRecepcion = crearArea();
    private JTextArea areaAlmacen = crearArea();
    private JTextArea areaClasificacion = crearArea();
    private JTextArea areaEmpaquetado = crearArea();
    private JTextArea[] areasRutas = new JTextArea[4];
    private JLabel[] etiquetasRepartidores = new JLabel[4];
    private JTextArea areaLog = crearArea();
    private JLabel etiquetaEstado = new JLabel("Estado: DETENIDO");

    private Timer timer;

    public VentanaPrincipal() {
        setTitle("Centro Logístico - Sistema de Paquetería");
        setSize(1300, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        add(crearPanelSuperior(), BorderLayout.NORTH);
        add(crearPanelCentro(), BorderLayout.CENTER);
        add(crearPanelLog(), BorderLayout.SOUTH);

      
        timer = new Timer(500, e -> actualizar());
        timer.start();
    }

    

    private JProgressBar crearBarra() {
        JProgressBar barra = new JProgressBar();
        barra.setStringPainted(true);
        return barra;
    }

    private JTextArea crearArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        return area;
    }

    private JPanel crearPanelZona(String titulo, JProgressBar barra, JComponent contenido) {
        JPanel panel = new JPanel(new BorderLayout(3, 3));
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        panel.add(barra, BorderLayout.NORTH);
        panel.add(contenido, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("CENTRO LOGÍSTICO - SISTEMA DE PAQUETERÍA", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(titulo, BorderLayout.NORTH);

        JPanel botones = new JPanel(new FlowLayout());
        JButton btnIniciar = new JButton("INICIAR");
        JButton btnPausar = new JButton("PAUSAR");
        JButton btnReanudar = new JButton("REANUDAR");
        JButton btnDetener = new JButton("DETENER");
        JButton btnReiniciar = new JButton("REINICIAR");
        JButton btnEstadisticas = new JButton("ESTADÍSTICAS");
        JButton btnBuscar = new JButton("BUSCAR PAQUETE");

        btnIniciar.addActionListener(e -> centro.iniciar());
        btnPausar.addActionListener(e -> centro.pausar());
        btnReanudar.addActionListener(e -> centro.reanudar());
        btnDetener.addActionListener(e -> centro.detener());
        btnReiniciar.addActionListener(e -> centro.reiniciar());
        btnEstadisticas.addActionListener(e -> mostrarEstadisticas());
        btnBuscar.addActionListener(e -> buscarPaquete());

        botones.add(btnIniciar);
        botones.add(btnPausar);
        botones.add(btnReanudar);
        botones.add(btnDetener);
        botones.add(btnReiniciar);
        botones.add(btnEstadisticas);
        botones.add(btnBuscar);
        etiquetaEstado.setFont(new Font("SansSerif", Font.BOLD, 14));
        botones.add(etiquetaEstado);

        panel.add(botones, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelCentro() {
        JPanel centroPanel = new JPanel(new GridLayout(3, 1, 5, 5));

       
        JPanel fila1 = new JPanel(new GridLayout(1, 3, 5, 5));
        fila1.add(crearPanelZona("RECEPCIÓN", barraRecepcion, new JScrollPane(areaRecepcion)));
        fila1.add(crearPanelZona("ALMACÉN", barraAlmacen, new JScrollPane(areaAlmacen)));
        fila1.add(crearPanelZona("CLASIFICACIÓN", barraClasificacion, new JScrollPane(areaClasificacion)));

      
        JPanel fila2 = new JPanel(new GridLayout(1, 2, 5, 5));
        fila2.add(crearPanelZona("EMPAQUETADO", barraEmpaquetado, new JScrollPane(areaEmpaquetado)));

        JPanel panelRutas = new JPanel(new GridLayout(1, 4, 3, 3));
        for (int i = 0; i < areasRutas.length; i++) {
            areasRutas[i] = crearArea();
            JScrollPane scroll = new JScrollPane(areasRutas[i]);
            scroll.setBorder(BorderFactory.createTitledBorder(CentroControl.RUTAS[i]));
            panelRutas.add(scroll);
        }
        fila2.add(crearPanelZona("EXPEDICIÓN", barraExpedicion, panelRutas));

     
        JPanel fila3 = new JPanel(new GridLayout(1, 4, 5, 5));
        fila3.setBorder(BorderFactory.createTitledBorder("REPARTIDORES"));
        for (int i = 0; i < etiquetasRepartidores.length; i++) {
            etiquetasRepartidores[i] = new JLabel("", SwingConstants.CENTER);
            etiquetasRepartidores[i].setBorder(BorderFactory.createEtchedBorder());
            etiquetasRepartidores[i].setFont(new Font("SansSerif", Font.PLAIN, 13));
            fila3.add(etiquetasRepartidores[i]);
        }

        centroPanel.add(fila1);
        centroPanel.add(fila2);
        centroPanel.add(fila3);
        return centroPanel;
    }

    private JScrollPane crearPanelLog() {
        JScrollPane scroll = new JScrollPane(areaLog);
        scroll.setBorder(BorderFactory.createTitledBorder("REGISTRO DEL SISTEMA"));
        scroll.setPreferredSize(new Dimension(1300, 170));
        return scroll;
    }

   

    private void actualizar() {
        actualizarZona(barraRecepcion, areaRecepcion, centro.getRecepcion());
        actualizarZona(barraAlmacen, areaAlmacen, centro.getAlmacen());

      
        actualizarBarra(barraClasificacion, centro.getClasificacion());
        String textoClasif = "--- Clasificadores ---\n";
        HiloClasific[] clasificadores = centro.getClasificadores();
        for (int i = 0; i < clasificadores.length; i++) {
            textoClasif += textoTrabajador("Clasificador " + clasificadores[i].getNumero(),
                    clasificadores[i].getActual());
        }
        textoClasif += "\n--- Clasificados (esperando) ---\n" + centro.getClasificacion().getContenido();
        ponerTexto(areaClasificacion, textoClasif);

        
        actualizarBarra(barraEmpaquetado, centro.getEmpaquetado());
        String textoEmp = "--- Empaquetadores ---\n";
        HiloEmpaquetador[] empaquetadores = centro.getEmpaquetadores();
        for (int i = 0; i < empaquetadores.length; i++) {
            textoEmp += textoTrabajador("Empaquetador " + empaquetadores[i].getNumero(),
                    empaquetadores[i].getActual());
        }
        ponerTexto(areaEmpaquetado, textoEmp);

      
        actualizarBarra(barraExpedicion, centro.getExpedicion());
        for (int i = 0; i < areasRutas.length; i++) {
            ponerTexto(areasRutas[i], centro.getExpedicion().getContenidoDeRuta(CentroControl.RUTAS[i]));
        }

        
        HiloRepartidor[] repartidores = centro.getRepartidores();
        for (int i = 0; i < repartidores.length; i++) {
            HiloRepartidor r = repartidores[i];
            String lleno = "";
            if (r.getCantidadCarga() == r.getCapacidad()) {
                lleno = " [ LLENO ]";
            }
            etiquetasRepartidores[i].setText("<html><center><b>Repartidor " + r.getIdRep()
                    + " - " + r.getNombre() + "</b><br>" + r.getRuta()
                    + "<br>Estado: " + r.getEstado()
                    + "<br>Capacidad: " + r.getCantidadCarga() + "/" + r.getCapacidad() + lleno
                    + "<br>Entregados: " + centro.getEstadisticas().getEntregasRepartidor(r.getIdRep()) + "</center></html>");
        }

       
        String log = centro.getRegistro().getTexto();
        if (areaLog.getText().equals(log) == false) {
            areaLog.setText(log);
            areaLog.setCaretPosition(areaLog.getDocument().getLength());
        }

     
        if (centro.isCorriendo() == false) {
            etiquetaEstado.setText("Estado: DETENIDO");
        } else if (centro.isPausado()) {
            etiquetaEstado.setText("Estado: EN PAUSA");
        } else {
            etiquetaEstado.setText("Estado: EN MARCHA");
        }
    }

    private void actualizarZona(JProgressBar barra, JTextArea area, ZonaLogistica zona) {
        actualizarBarra(barra, zona);
        ponerTexto(area, zona.getContenido());
    }

    private void actualizarBarra(JProgressBar barra, ZonaLogistica zona) {
        int ocupacion = zona.getOcupacion();
        barra.setMaximum(zona.getCapacidad());
        barra.setValue(ocupacion);
        barra.setString(ocupacion + " / " + zona.getCapacidad() + " paquetes");
    }

    private String textoTrabajador(String nombre, Paquete p) {
        if (p == null) {
            return nombre + " → libre\n";
        }
        return nombre + " → " + p.getCodigo() + " (" + p.getEstado() + ")\n";
    }

   
    private void ponerTexto(JTextArea area, String texto) {
        if (area.getText().equals(texto) == false) {
            area.setText(texto);
        }
    }

    private void mostrarEstadisticas() {
        int pendientes = centro.getRecepcion().getOcupacion() + centro.getAlmacen().getOcupacion();
        JTextArea area = new JTextArea(centro.getEstadisticas().getResumen(pendientes));
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JOptionPane.showMessageDialog(this, area, "ESTADÍSTICAS", JOptionPane.INFORMATION_MESSAGE);
    }

    private void buscarPaquete() {
        String codigo = JOptionPane.showInputDialog(this, "Código del paquete (ej. PKG-015 o 15):",
                "BUSCAR PAQUETE", JOptionPane.QUESTION_MESSAGE);
        if (codigo == null || codigo.trim().isEmpty()) {
            return;
        }
        codigo = codigo.trim().toUpperCase();
        if (codigo.matches("[0-9]+")) {
            codigo = String.format("PKG-%03d", Integer.parseInt(codigo)); 
        }

        String ficha = centro.buscarPaquete(codigo);
        if (ficha == null) {
            JOptionPane.showMessageDialog(this, "No se encontró el paquete " + codigo,
                    "BUSCAR PAQUETE", JOptionPane.WARNING_MESSAGE);
        } else {
            JTextArea area = new JTextArea(ficha);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 14));
            JOptionPane.showMessageDialog(this, area, "PAQUETE " + codigo,
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
