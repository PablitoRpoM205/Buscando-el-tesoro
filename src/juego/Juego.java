package juego;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Juego {

    private static JFrame frame;
    private static Logica panelJuego;
    private static String nombreJugador = null;

    public static void mostrarMenuPrincipal() {
        frame = new JFrame("Buscando el Tesoro");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 750);
        frame.setLayout(new BorderLayout(20, 20));
        JLabel titulo = new JLabel("Buscando el Tesoro", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titulo.setForeground(new Color(30, 144, 255));
        frame.add(titulo, BorderLayout.NORTH);

        JPanel panelMenu = new JPanel();
        panelMenu.setLayout(new GridLayout(5, 1, 10, 10));

        JButton btnJugar = crearBoton("Jugar", new Color(75, 123, 236));
        btnJugar.addActionListener(e -> iniciarJuego());

        JButton btnComoJugar = crearBoton("¿Cómo jugar?", new Color(126, 220, 173));
        btnComoJugar.addActionListener(e -> mostrarInstrucciones());

        JButton btnResultados = crearBoton("Ver Resultados", new Color(72, 209, 204));
        btnResultados.addActionListener(e -> mostrarResultados());

        JButton btnSalir = crearBoton("Salir", new Color(255, 99, 71));
        btnSalir.addActionListener(e -> System.exit(0));

        panelMenu.add(btnJugar);
        panelMenu.add(btnComoJugar);
        panelMenu.add(btnResultados);
        panelMenu.add(btnSalir);

        frame.add(panelMenu, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    private static JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Verdana", Font.BOLD, 18));
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(color.darker(), 2));
        boton.setOpaque(true);
        boton.setPreferredSize(new Dimension(200, 50));

        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                boton.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                boton.setBackground(color);
            }
        });

        return boton;
    }

    private static void iniciarJuego() {
        nombreJugador = JOptionPane.showInputDialog("Ingrese su nombre:");
        if (nombreJugador == null || nombreJugador.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "El nombre del jugador es obligatorio.");
            return;
        }

        frame.getContentPane().removeAll();
        panelJuego = new Logica(nombreJugador);
        frame.add(panelJuego, BorderLayout.CENTER);
        JButton btnMenuPrincipal = crearBoton("Menú principal", new Color(81, 212, 232));
        btnMenuPrincipal.addActionListener(e -> regresarAlMenuPrincipal());
        frame.add(btnMenuPrincipal, BorderLayout.SOUTH);

        frame.revalidate();
        frame.repaint();
    }

    private static void mostrarInstrucciones() {
        JOptionPane.showMessageDialog(frame, "Instrucciones del juego:\n"
                + "- Usa las teclas W, A, S, D o las flechas para moverte.\n"
                + "- Tu misión es encontrar el tesoro que se encuentra a una distancia de 10 celdas en forma de L.\n"
                + "- Ganas la partida si encuentras el tesoro en 10 pasos y formando una L de distintas formas.\n"
                + "- Si pisas una mina, pierdes una vida y regresas a tu posición inicial.\n"
                + "- Pierdes la partida si pierdes las tres vidas.\n"
                + "- No es posible salir del tablero.\n"
                + "- Puedes regresar al menú principal con el botón 'Menú Principal' o con la tecla Esc.");
    }

    private static void mostrarResultados() {
        if (Logica.getEstadisticas().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Aún no hay resultados para mostrar.");
            return;
        }
        ArrayList<Estadisticas> estadisticas = Logica.getEstadisticas();
        String columnas[] = {"Jugador", "Tiempo (segundos)", "Resultado"};
        Object datos[][] = new Object[estadisticas.size()][3];

        for (int i = 0; i < estadisticas.size(); i++) {
            Estadisticas obj = estadisticas.get(i);
            datos[i][0] = obj.getNombre();
            datos[i][1] = obj.getTiempoJuego();
            datos[i][2] = obj.getResultado();
        }

        JTable tabla = new JTable(datos, columnas);
        JScrollPane scrollPane = new JScrollPane(tabla);
        tabla.setFillsViewportHeight(true);
        JOptionPane.showMessageDialog(null, scrollPane, "Resultados", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void regresarAlMenuPrincipal() {
        frame.getContentPane().removeAll();
        mostrarMenuPrincipal();
        frame.revalidate();
        frame.repaint();
    }

    public static void main(String[] args) {
        //Evita errores relacionados con el manejo de hilos
        SwingUtilities.invokeLater(Juego::mostrarMenuPrincipal);
    }
}
