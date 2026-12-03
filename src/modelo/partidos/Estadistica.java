package modelo.partidos;

import modelo.deportes.JugadorEquipo;

/**
 * Estadística de un jugador en un partido. Hay una subclase por deporte.
 */
public abstract class Estadistica {

	protected JugadorEquipo jugador;

	public Estadistica(JugadorEquipo jugador) {
		this.jugador = jugador;
	}

	public JugadorEquipo getJugador() {
		return jugador;
	}

	/**
	 * Tiene que coincidir con el nombre del DeporteEquipo.
	 */
	public abstract String getNombreDeporte();

	/**
	 * Lo que cuenta para el jugador destacado: asistencias, puntos o aces.
	 */
	public abstract int valorDestacado();

	/**
	 * El dato número i, en el orden de los nombres del deporte (por ejemplo, DATOS de EstadisticaFutbol).
	 * Lo usa la gráfica de barras para comparar a los jugadores.
	 */
	public abstract int getDato(int indice);

	/**
	 * Cuántos datos tiene la estadística de este deporte.
	 */
	public abstract int getCantidadDatos();
}
