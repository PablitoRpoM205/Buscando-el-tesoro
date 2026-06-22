package juego;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class Logica extends JPanel implements ActionListener {

    private final int TAMANO = 40;
    private final int TAMANO_CELDA = 15;
    private final int MINAS = 10;
    private final char[][] tablero = new char[TAMANO][TAMANO];
    private int jugadorX, jugadorY, tesoroX, tesoroY, jugadorXinicial, jugadorYfinal;
    private int vidas = 3;
    private boolean juegoActivo = true;
    private int pasos = 0;
    private long tiempoInicio;
    private Random random = new Random();
    private String nombreJugador;
    private static ArrayList<Estadisticas> matrizEstadisticas = new ArrayList<>();
    private String direccionAnterior = "";
    private int cambiosDireccion = 0;
    private int minasx[] = new int[MINAS];
    private int minasy[] = new int[MINAS];

    public Logica(String nombreJugador) {
        this.nombreJugador = nombreJugador;
        inicializarTablero();
        colocarJugador();
        colocarTesoro();
        colocarMinas();
        tiempoInicio = System.currentTimeMillis(); // Inicio del cronómetro

        setPreferredSize(new Dimension(TAMANO * TAMANO_CELDA, TAMANO * TAMANO_CELDA));
        setBackground(Color.WHITE);
        setFocusable(true);
        addKeyListener(new MovimientoJugador());

        Timer timer = new Timer(100, this);
        timer.start();
    }

    private void inicializarTablero() {
        for (int i = 0; i < TAMANO; i++) {
            for (int j = 0; j < TAMANO; j++) {
                tablero[i][j] = '.';
            }
        }
    }

    private void colocarJugador() {
        jugadorX = random.nextInt(TAMANO);
        jugadorY = random.nextInt(TAMANO);
        tablero[jugadorX][jugadorY] = 'J';
        jugadorXinicial = jugadorX;
        jugadorYfinal = jugadorY;
    }

    private void colocarTesoro() {
        do {
            tesoroX = random.nextInt(TAMANO);
            tesoroY = random.nextInt(TAMANO);
        } while (!verificarDistanciaL(jugadorX, jugadorY, tesoroX, tesoroY));
        tablero[tesoroX][tesoroY] = 'W';
    }

    private void colocarMinas() {
        int cantidadMinas = MINAS;
        int minasColocadas = 0;
        int posicion = -1;

        while (minasColocadas < cantidadMinas) {
            int x = (int) (Math.random() * (TAMANO - 1));
            int y = (int) (Math.random() * (TAMANO - 1));
            minasx[minasColocadas] = x;
            minasy[minasColocadas] = y;

            // Evitar colocar minas donde ya hay un jugador, tesoro o una mina
            if (tablero[x][y] == '.' && (x != jugadorX || y != jugadorY) && (x != tesoroX || y != tesoroY)) {
                posicion++;
                minasx[posicion] = x;
                minasy[posicion] = y;

                minasColocadas++;
            }
        }
        for (int i = 0; i < MINAS; i++) {
            int m = minasx[i];
            int n = minasy[i];
            tablero[m][n] = '*';
        }
    }

    private boolean verificarDistanciaL(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x1 - x2);
        int dy = Math.abs(y1 - y2);
        return (dx == 1 && dy == 9) || (dx == 9 && dy == 1)
                || (dx == 2 && dy == 8) || (dx == 8 && dy == 2)
                || (dx == 3 && dy == 7) || (dx == 7 && dy == 3)
                || (dx == 4 && dy == 6) || (dx == 6 && dy == 4)
                || (dx == 5 && dy == 5);
    }

    private boolean esMovimientoValido(int x, int y) {
        return x >= 0 && x < TAMANO && y >= 0 && y < TAMANO;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int i = 0; i < TAMANO; i++) {
            for (int j = 0; j < TAMANO; j++) {
                if (tablero[i][j] == 'J') {
                    g.setColor(Color.BLUE);
                } /*else if (tablero[i][j] == 'W') {
                    g.setColor(Color.YELLOW);
                } else if (tablero[i][j] == '*') {
                    g.setColor(Color.RED);
                } */ else if (tablero[i][j] == 'X') {
                    g.setColor(Color.CYAN);
                } else {
                    g.setColor(Color.LIGHT_GRAY);
                }
                g.fillRect(j * TAMANO_CELDA, i * TAMANO_CELDA, TAMANO_CELDA, TAMANO_CELDA);
                g.setColor(Color.BLACK);
                g.drawRect(j * TAMANO_CELDA, i * TAMANO_CELDA, TAMANO_CELDA, TAMANO_CELDA);
            }
        }
        long tiempoTranscurrido = (System.currentTimeMillis() - tiempoInicio) / 1000;
        g.setColor(Color.BLACK);
        g.setFont(new Font("Verdana", Font.BOLD, 18));
        g.drawString("Vidas: " + vidas + " | Pasos: " + pasos + " | Tiempo: " + tiempoTranscurrido + "s", 10, TAMANO * TAMANO_CELDA + 20);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        repaint();
    }

    private class MovimientoJugador extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {
            if (!juegoActivo) {
                return;
            }

            int nuevaX = jugadorX;
            int nuevaY = jugadorY;
            String nuevaDireccion = "";

            switch (e.getKeyCode()) {
                case KeyEvent.VK_W:
                case KeyEvent.VK_UP:
                    nuevaX--;
                    nuevaDireccion = "arriba";
                    break;
                case KeyEvent.VK_S:
                case KeyEvent.VK_DOWN:
                    nuevaX++;
                    nuevaDireccion = "abajo";
                    break;
                case KeyEvent.VK_A:
                case KeyEvent.VK_LEFT:
                    nuevaY--;
                    nuevaDireccion = "izquierda";
                    break;
                case KeyEvent.VK_D:
                case KeyEvent.VK_RIGHT:
                    nuevaY++;
                    nuevaDireccion = "derecha";
                    break;
                case KeyEvent.VK_ESCAPE:
                    juegoActivo = false;
                    Juego.mostrarMenuPrincipal();
                    Window ventana = SwingUtilities.getWindowAncestor(Logica.this);
                    if (ventana != null) {
                        ventana.dispose();
                    }
                    return;
            }
            if (!esMovimientoValido(nuevaX, nuevaY)) {
                JOptionPane.showMessageDialog(null, "No es posible salir del tablero.");
                return;
            }
            // Contar cambios de dirección
            if (!nuevaDireccion.equals(direccionAnterior) && !direccionAnterior.isEmpty()) {
                cambiosDireccion++;
            }
            direccionAnterior = nuevaDireccion;

            if (tablero[nuevaX][nuevaY] == 'X') {
                tablero[jugadorX][jugadorY] = '.';
                pasos--;
                if (pasos == 0) {
                    direccionAnterior = "";
                    cambiosDireccion = 0;
                }
            } else {
                tablero[jugadorX][jugadorY] = 'X';
                pasos++;
            }

            jugadorX = nuevaX;
            jugadorY = nuevaY;
            verificarColisiones();
            repaint();
        }

    }

    private void verificarColisiones() {
        if (jugadorX == tesoroX && jugadorY == tesoroY) {
            if (pasos == 10 && cambiosDireccion == 1) {
                juegoActivo = false;
                registrarResultado("Ganó");
                mostrarMensajeResultado("¡Felicidades! Has encontrado el tesoro.");
            } else {
                JOptionPane.showMessageDialog(null, "Error. Inténtalo de nuevo.");
                volveraEmpezar();
            }
        } else if (jugadorX == jugadorXinicial && jugadorY == jugadorYfinal) {
            volveraEmpezar();
        } else if (tablero[jugadorX][jugadorY] == '*') {
            JOptionPane.showMessageDialog(null, "¡PISASTE UNA MINA! Pierdes una vida.");
            vidas--;
            if (vidas == 0) {
                juegoActivo = false;
                registrarResultado("Perdió");
                mostrarMensajeResultado("¡Perdiste! No te quedan vidas.");
            } else {
                volveraEmpezar();
            }
        } else {
            tablero[jugadorX][jugadorY] = 'J';
        }
    }

    private void volveraEmpezar() {
        inicializarTablero();
        tablero[jugadorXinicial][jugadorYfinal] = 'J';
        tablero[tesoroX][tesoroY] = 'W';
        jugadorX = jugadorXinicial;
        jugadorY = jugadorYfinal;
        for (int i = 0; i < MINAS; i++) {
            int m = minasx[i];
            int n = minasy[i];
            tablero[m][n] = '*';
        }
        pasos = 0;
        direccionAnterior = "";
        cambiosDireccion = 0;
    }

    private void registrarResultado(String resultado) {
        long tiempoFinal = System.currentTimeMillis();
        long tiempoJuego = (tiempoFinal - tiempoInicio) / 1000;
        matrizEstadisticas.add(new Estadisticas(nombreJugador, tiempoJuego, resultado));
    }

    private void mostrarMensajeResultado(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
        Juego.mostrarMenuPrincipal();
        Window ventana = SwingUtilities.getWindowAncestor(Logica.this);
        if (ventana != null) {
            ventana.dispose();
        }

    }

    public static ArrayList<Estadisticas> getEstadisticas() {
        return matrizEstadisticas;
    }
}
