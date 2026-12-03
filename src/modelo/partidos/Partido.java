package modelo.partidos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.usuarios.Entrenador;

/**
 * Partido de un deporte de conjunto. Puede ser interno o de competencia.
 */
public abstract class Partido {

	protected int id;
	protected LocalDate fecha;
	protected int marcadorLocal;
	protected int marcadorVisitante;
	protected boolean jugado;
	protected List<Estadistica> estadisticas;
	// Entrenador a cargo: en un interno, quien lo programó; en uno oficial, el responsable
	protected Entrenador entrenador;
	// Jugadores alineados de los dos equipos (cada uno sabe de qué equipo es)
	protected List<JugadorEquipo> alineados;

	public Partido(int id, LocalDate fecha) {
		this.id = id;
		this.fecha = fecha;
		this.marcadorLocal = 0;
		this.marcadorVisitante = 0;
		this.jugado = false;
		this.estadisticas = new ArrayList<Estadistica>();
		this.entrenador = null;
		this.alineados = new ArrayList<JugadorEquipo>();
	}

	public int getId() {
		return id;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public int getMarcadorLocal() {
		return marcadorLocal;
	}

	public int getMarcadorVisitante() {
		return marcadorVisitante;
	}

	public boolean isJugado() {
		return jugado;
	}

	public void registrarResultado(int marcadorLocal, int marcadorVisitante) {
		this.marcadorLocal = marcadorLocal;
		this.marcadorVisitante = marcadorVisitante;
		this.jugado = true;
	}

	public List<Estadistica> getEstadisticas() {
		return estadisticas;
	}

	public void agregarEstadistica(Estadistica estadistica) {
		estadisticas.add(estadistica);
	}

	/**
	 * Si el jugador tiene estadística es porque jugó el partido.
	 */
	public boolean tieneEstadisticaDe(JugadorEquipo jugador) {
		return getEstadisticaDe(jugador) != null;
	}

	/**
	 * Null si el jugador no jugó.
	 */
	public Estadistica getEstadisticaDe(JugadorEquipo jugador) {
		for (Estadistica estadistica : estadisticas) {
			if (estadistica.getJugador() == jugador) {
				return estadistica;
			}
		}
		return null;
	}

	/**
	 * Cada tipo de partido sabe qué equipos lo juegan.
	 */
	public Entrenador getEntrenador() {
		return entrenador;
	}

	public void setEntrenador(Entrenador entrenador) {
		this.entrenador = entrenador;
	}

	// Alineación (HU-T05)

	/**
	 * Reemplaza la alineación del equipo por estos jugadores. La del otro equipo no cambia.
	 */
	public void definirAlineacion(Equipo equipo, List<JugadorEquipo> jugadores) {
		List<JugadorEquipo> otros = new ArrayList<JugadorEquipo>();
		for (JugadorEquipo jugador : alineados) {
			if (jugador.getEquipo() != equipo) {
				otros.add(jugador);
			}
		}
		otros.addAll(jugadores);
		alineados = otros;
	}

	public List<JugadorEquipo> getAlineacion(Equipo equipo) {
		List<JugadorEquipo> alineacion = new ArrayList<JugadorEquipo>();
		for (JugadorEquipo jugador : alineados) {
			if (jugador.getEquipo() == equipo) {
				alineacion.add(jugador);
			}
		}
		return alineacion;
	}

	public List<JugadorEquipo> getAlineados() {
		return alineados;
	}

	public boolean estaAlineado(JugadorEquipo jugador) {
		return alineados.contains(jugador);
	}

	/**
	 * Si el jugador puede ser alineado según las reglas del partido: en uno oficial
	 * tiene que estar en la nómina; en uno interno basta con ser del equipo.
	 */
	public abstract boolean estaEnNomina(JugadorEquipo jugador);

	public abstract boolean participa(Equipo equipo);

	public abstract DeporteEquipo getDeporte();

	public abstract String getNombreLocal();

	public abstract String getNombreVisitante();

	/**
	 * Si el equipo juega de local. Sirve para saber cuál marcador es el suyo.
	 */
	public abstract boolean esLocal(Equipo equipo);

	/**
	 * Goles, puntos o sets que anotó el equipo en este partido.
	 */
	public int getMarcadorDe(Equipo equipo) {
		return esLocal(equipo) ? marcadorLocal : marcadorVisitante;
	}

	/**
	 * Goles, puntos o sets que le anotaron al equipo en este partido.
	 */
	public int getMarcadorRivalDe(Equipo equipo) {
		return esLocal(equipo) ? marcadorVisitante : marcadorLocal;
	}

	/**
	 * Sirve para saber dónde aplica una suspensión: los internos con los internos,
	 * y los de competencia con los de su misma competencia.
	 */
	public abstract boolean mismoContexto(Partido otro);
}
