package presentacion.deportes;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Estadistica;
import modelo.partidos.PartidoInterno;

/**
 * Equipos y partidos internos del entrenador (HU-T04, HU-T06, HU-T07 y HU-T08):
 * ver sus equipos, programar partidos internos y registrar resultados, estadísticas y tarjetas.
 * La lista de equipos, el detalle y la lista de partidos observan al gestor de deportes.
 */
@SuppressWarnings("serial")
public class FEquiposEntrenador extends FEquipos {

	private PPartidosInternos pPartidos;
	private PBotonesEntrenador pBotones;

	public FEquiposEntrenador(Controlador controlador) {
		super(controlador, "Equipos y partidos internos");

		// EAST: partidos internos; SOUTH: acciones
		this.pPartidos = new PPartidosInternos(this);
		this.add(this.pPartidos, BorderLayout.EAST);
		this.observar(this.gestor, this.pPartidos);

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
	 * Todos los equipos activos, porque el rival puede ser de otro entrenador.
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

	public List<PartidoInterno> getPartidosInternos() {
		return this.controlador.getClub().getPartidosInternos();
	}

	public PartidoInterno getPartidoSeleccionado() {
		return this.pPartidos.getSeleccionado();
	}

	public LocalDate getFechaActual() {
		return this.controlador.getClub().getFechaActual();
	}

	/**
	 * Jugadores activos de los dos equipos que pueden jugar el partido.
	 */
	public List<JugadorEquipo> getJugadoresHabilitados(PartidoInterno partido) {
		List<JugadorEquipo> todos = new ArrayList<JugadorEquipo>();
		todos.addAll(partido.getLocal().getJugadoresActivos());
		todos.addAll(partido.getVisitante().getJugadoresActivos());
		return PEstadistica.habilitados(todos, partido);
	}

	// Acciones

	public PartidoInterno programarPartido(Equipo local, Equipo visitante, LocalDate fecha, String proposito)
			throws ClubException {
		return this.gestor.programarPartidoInterno(this.controlador.getUsuario(), local.getNombre(),
				visitante.getNombre(), fecha, proposito);
	}

	public void registrarResultado(PartidoInterno partido, int local, int visitante) throws ClubException {
		this.gestor.registrarResultadoInterno(this.controlador.getUsuario(), partido, local, visitante);
	}

	public void registrarEstadistica(PartidoInterno partido, Estadistica estadistica) throws ClubException {
		this.gestor.registrarEstadistica(this.controlador.getUsuario(), partido, estadistica.getJugador(),
				estadistica);
	}
}
