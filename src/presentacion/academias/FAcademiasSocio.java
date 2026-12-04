package presentacion.academias;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.academias.Disciplina;
import modelo.academias.Inscripcion;
import modelo.academias.Instalacion;
import modelo.academias.Modalidad;
import modelo.academias.Nivel;
import modelo.academias.PartidoPractica;
import modelo.academias.Reserva;
import modelo.entrenamiento.Convocatoria;
import modelo.usuarios.Socio;

/**
 * Academias y prácticas del socio: inscribirse en una academia, reservar, registrar el ingreso,
 * cancelar, programar partidos de práctica, ver su historial y el ranking, y ver sus convocatorias
 * de entrenamiento. El resultado de los partidos lo registra el entrenador (HU-T10).
 * Los paneles de academias observan al gestor de academias y el de entrenamientos al de entrenamiento.
 */
@SuppressWarnings("serial")
public class FAcademiasSocio extends FAcademias {

	private PMisAcademias pAcademias;
	private PMisReservas pReservas;
	private PMisPartidos pPartidos;
	private PMisEntrenamientos pEntrenamientos;

	public FAcademiasSocio(Controlador controlador) {
		super(controlador, "Academias y prácticas");

		this.pAcademias = new PMisAcademias(this);
		this.pestanas.addTab("Mis academias", this.pAcademias);
		this.observar(this.gestor, this.pAcademias);

		this.pReservas = new PMisReservas(this);
		this.pestanas.addTab("Mis reservas", this.pReservas);
		this.observar(this.gestor, this.pReservas);

		this.pPartidos = new PMisPartidos(this);
		this.pestanas.addTab("Partidos de práctica", this.pPartidos);
		this.observar(this.gestor, this.pPartidos);

		this.pEntrenamientos = new PMisEntrenamientos(this);
		this.pestanas.addTab("Mis entrenamientos", this.pEntrenamientos);
		this.observar(controlador.getGestorEntrenamiento(), this.pEntrenamientos);

		this.terminar();
	}

	// Datos que piden los paneles

	public Socio getSocio() {
		return (Socio) this.controlador.getUsuario();
	}

	public LocalDate getHoy() {
		return this.controlador.getClub().getFechaActual();
	}

	public List<Inscripcion> consultarPerfil() throws ClubException {
		return this.gestor.consultarPerfil(this.getSocio(), this.getSocio().getSocioID());
	}

	/**
	 * HU-S06: puesto del socio en el ranking de la disciplina.
	 */
	public int consultarPosicion(Disciplina disciplina) throws ClubException {
		return this.gestor.consultarPosicionRanking(this.getSocio(), this.getSocio().getSocioID(), disciplina.getNombre());
	}

	/**
	 * ELO actual en la disciplina, o null si no está inscrito.
	 */
	public Integer getEloActual(Disciplina disciplina) {
		Inscripcion inscripcion = this.getSocio().getInscripcion(disciplina);
		return inscripcion == null ? null : inscripcion.getPuntajeELO();
	}

	public List<Reserva> getMisReservas() {
		return this.getSocio().getReservas();
	}

	/**
	 * Socios inscritos en la disciplina, para escoger los participantes de un partido.
	 */
	public List<Socio> getInscritos(Disciplina disciplina) {
		List<Socio> inscritos = new ArrayList<Socio>();
		if (disciplina != null) {
			for (Inscripcion inscripcion : disciplina.getInscripciones()) {
				inscritos.add(inscripcion.getSocio());
			}
		}
		return inscritos;
	}

	public List<PartidoPractica> consultarMisPartidos() throws ClubException {
		return this.gestor.consultarPartidosDe(this.getSocio(), this.getSocio().getSocioID());
	}

	public List<PartidoPractica> consultarHistorial(Disciplina disciplina, LocalDate desde, LocalDate hasta)
			throws ClubException {
		return this.gestor.consultarHistorial(this.getSocio(), this.getSocio().getSocioID(), disciplina.getNombre(),
				desde, hasta);
	}

	public List<Convocatoria> consultarConvocatorias() throws ClubException {
		return this.controlador.getGestorEntrenamiento().consultarConvocatoriasSocio(this.getSocio(),
				this.getSocio().getSocioID());
	}

	// Acciones

	public Inscripcion inscribirme(Disciplina disciplina, Nivel nivel) throws ClubException {
		return this.inscribir(this.getSocio(), disciplina, nivel);
	}

	public Reserva reservar(Instalacion instalacion, LocalDate fecha, LocalTime inicio, LocalTime fin,
			int numJugadores, Modalidad modalidad) throws ClubException {
		return this.gestor.reservar(this.getSocio(), instalacion.getId(), fecha, inicio, fin, numJugadores, modalidad);
	}

	public void registrarIngreso(Reserva reserva, boolean llevaBebidaCaliente) throws ClubException {
		this.gestor.registrarIngreso(this.getSocio(), reserva.getId(), llevaBebidaCaliente);
	}

	public void cancelarReserva(Reserva reserva) throws ClubException {
		this.gestor.cancelarReserva(this.getSocio(), reserva.getId());
	}

	public PartidoPractica programarPartido(Reserva reserva, List<Socio> participantes) throws ClubException {
		List<String> ids = new ArrayList<String>();
		for (Socio socio : participantes) {
			ids.add(socio.getSocioID());
		}
		return this.gestor.programarPartidoPractica(this.getSocio(), reserva.getId(), ids);
	}
}
