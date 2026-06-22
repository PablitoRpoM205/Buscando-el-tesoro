package juego;

public class Estadisticas {

    private String nombre;
    private long tiempoJuego;
    private String resultado;

    public Estadisticas(String nombre, long tiempoJuego, String resultado) {
        this.nombre = nombre;
        this.tiempoJuego = tiempoJuego;
        this.resultado = resultado;
    }

    public Estadisticas() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public long getTiempoJuego() {
        return tiempoJuego;
    }

    public void setTiempoJuego(long tiempoJuego) {
        this.tiempoJuego = tiempoJuego;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }
}
