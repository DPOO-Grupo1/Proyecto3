package presentacion.deportes;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.competencias.Competencia;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Estadistica;
import modelo.partidos.Partido;
import modelo.partidos.PartidoCompetencia;
import modelo.partidos.PartidoInterno;

/**
 * Equipos y partidos del entrenador (HU-T04 a HU-T09): ver sus equipos, programar partidos internos,
 * definir alineaciones y registrar resultados, estadísticas y tarjetas de los partidos internos
 * y de los oficiales de los que es responsable.
 * La lista de equipos y el detalle observan al gestor de deportes; la de partidos, a los dos gestores.
 */
@SuppressWarnings("serial")
public class FEquiposEntrenador extends FEquipos {

	private PPartidosEntrenador pPartidos;
	private PBotonesEntrenador pBotones;

	public FEquiposEntrenador(Controlador controlador) {
		super(controlador, "Equipos y partidos");

		// EAST: partidos; SOUTH: acciones
		this.pPartidos = new PPartidosEntrenador(this);
		this.add(this.pPartidos, BorderLayout.EAST);
		this.observar(this.gestor, this.pPartidos);
		this.observar(controlador.getGestorCompetencias(), this.pPartidos);

		this.pBotones = new PBotonesEntrenador(this);
		this.add(this.pBotones, BorderLayout.SOUTH);

		this.pLista.actualizar();
		this.pPartidos.actualizar();
		this.mostrar();
	}

	// Datos que piden los paneles

	/**
	 * Solo los equipos que entrena el usuario.
	 */
	@Override
	public List<Equipo> getEquipos() {
		List<Equipo> mios = new ArrayList<Equipo>();
		for (Equipo equipo : this.controlador.getClub().getEquipos()) {
			if (equipo.getEntrenador() == this.controlador.getUsuario()) {
				mios.add(equipo);
			}
		}
		return mios;
	}

	/**
	 * Todos los equipos activos, porque el rival de un partido interno puede ser de otro entrenador.
	 */
	public List<Equipo> getEquiposActivos() {
		List<Equipo> activos = new ArrayList<Equipo>();
		for (Equipo equipo : this.controlador.getClub().getEquipos()) {
			if (equipo.estaActivo()) {
				activos.add(equipo);
			}
		}
		return activos;
	}

	/**
	 * Los partidos internos y los oficiales de los que el usuario es responsable.
	 */
	public List<Partido> getPartidos() {
		List<Partido> partidos = new ArrayList<Partido>();
		partidos.addAll(this.controlador.getClub().getPartidosInternos());
		for (Competencia competencia : this.controlador.getClub().getCompetencias()) {
			for (PartidoCompetencia partido : competencia.getPartidos()) {
				if (partido.getEntrenador() == this.controlador.getUsuario()) {
					partidos.add(partido);
				}
			}
		}
		return partidos;
	}

	public Partido getPartidoSeleccionado() {
		return this.pPartidos.getSeleccionado();
	}

	public LocalDate getFechaActual() {
		return this.controlador.getClub().getFechaActual();
	}

	/**
	 * Los equipos del partido cuya alineación puede definir el usuario: los dos si está a cargo
	 * del partido, o los que entrena.
	 */
	public List<Equipo> getEquiposParaAlineacion(Partido partido) {
		List<Equipo> equipos = new ArrayList<Equipo>();
		for (Equipo equipo : this.controlador.getClub().getEquipos()) {
			boolean puede = partido.getEntrenador() == this.controlador.getUsuario()
					|| equipo.getEntrenador() == this.controlador.getUsuario();
			if (partido.participa(equipo) && puede) {
				equipos.add(equipo);
			}
		}
		return equipos;
	}

	/**
	 * Jugadores alineados que todavía no tienen estadística en el partido.
	 */
	public List<JugadorEquipo> getJugadoresParaEstadistica(Partido partido) {
		List<JugadorEquipo> jugadores = new ArrayList<JugadorEquipo>();
		for (JugadorEquipo jugador : partido.getAlineados()) {
			if (!partido.tieneEstadisticaDe(jugador)) {
				jugadores.add(jugador);
			}
		}
		return jugadores;
	}

	// Acciones: los partidos internos van al gestor de deportes y los oficiales al de competencias

	public PartidoInterno programarPartido(Equipo local, Equipo visitante, LocalDate fecha, String proposito)
			throws ClubException {
		return this.gestor.programarPartidoInterno(this.controlador.getUsuario(), local.getNombre(),
				visitante.getNombre(), fecha, proposito);
	}

	public void definirAlineacion(Partido partido, Equipo equipo, List<JugadorEquipo> jugadores)
			throws ClubException {
		this.gestor.definirAlineacion(this.controlador.getUsuario(), partido, equipo, jugadores);
	}

	public void registrarResultado(Partido partido, int local, int visitante) throws ClubException {
		if (partido instanceof PartidoInterno) {
			this.gestor.registrarResultadoInterno(this.controlador.getUsuario(), (PartidoInterno) partido, local,
					visitante);
		} else {
			this.controlador.getGestorCompetencias().registrarResultado(this.controlador.getUsuario(),
					(PartidoCompetencia) partido, local, visitante);
		}
	}

	public void registrarEstadistica(Partido partido, Estadistica estadistica) throws ClubException {
		if (partido instanceof PartidoInterno) {
			this.gestor.registrarEstadistica(this.controlador.getUsuario(), (PartidoInterno) partido,
					estadistica.getJugador(), estadistica);
		} else {
			this.controlador.getGestorCompetencias().registrarEstadistica(this.controlador.getUsuario(),
					(PartidoCompetencia) partido, estadistica.getJugador(), estadistica);
		}
	}
}
