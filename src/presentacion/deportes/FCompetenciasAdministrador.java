package presentacion.deportes;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import excepciones.ClubException;
import modelo.competencias.Competencia;
import modelo.competencias.EquipoExterno;
import modelo.competencias.EquipoInscrito;
import modelo.competencias.ParticipanteCompetencia;
import modelo.competencias.Formato;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Estadistica;
import modelo.partidos.PartidoCompetencia;
import modelo.usuarios.Entrenador;
import modelo.usuarios.Usuario;

/**
 * Competencias externas del administrador (HU-A17 a HU-A19, y alineación, resultados y estadísticas de
 * HU-T05, HU-T07 y HU-T09): además de consultar, crea competencias, agrega rivales, inscribe equipos
 * y programa partidos con su entrenador responsable.
 */
@SuppressWarnings("serial")
public class FCompetenciasAdministrador extends FConsultaCompetencias {

	private PBotonesCompetencias pBotones;

	public FCompetenciasAdministrador(Controlador controlador) {
		super(controlador, "Competencias externas");

		// SOUTH: acciones
		this.pBotones = new PBotonesCompetencias(this);
		this.add(this.pBotones, BorderLayout.SOUTH);

		this.pLista.actualizar();
		this.mostrar();
	}

	// Datos que piden los formularios

	public List<DeporteEquipo> getDeportes() {
		return this.controlador.getClub().getDeportes();
	}

	public List<Categoria> getCategorias() {
		return this.controlador.getClub().getCategorias();
	}

	public LocalDate getFechaActual() {
		return this.controlador.getClub().getFechaActual();
	}

	/**
	 * Equipos activos del deporte y la categoría de la competencia.
	 */
	public List<Equipo> getEquiposPara(Competencia competencia) {
		List<Equipo> candidatos = new ArrayList<Equipo>();
		for (Equipo equipo : this.controlador.getClub().getEquipos()) {
			if (equipo.estaActivo() && equipo.getDeporte() == competencia.getDeporte()
					&& equipo.getCategoria() == competencia.getCategoria()) {
				candidatos.add(equipo);
			}
		}
		return candidatos;
	}

	public List<Entrenador> getEntrenadores() {
		List<Entrenador> entrenadores = new ArrayList<Entrenador>();
		for (Usuario usuario : this.controlador.getClub().getUsuarios()) {
			if (usuario instanceof Entrenador) {
				entrenadores.add((Entrenador) usuario);
			}
		}
		return entrenadores;
	}

	/**
	 * Los equipos del club que juegan el partido (los rivales externos no tienen alineación).
	 */
	public List<Equipo> getEquiposDelClubEn(PartidoCompetencia partido) {
		List<Equipo> equipos = new ArrayList<Equipo>();
		ParticipanteCompetencia[] lados = { partido.getLocal(), partido.getVisitante() };
		for (ParticipanteCompetencia lado : lados) {
			if (lado instanceof EquipoInscrito) {
				equipos.add(((EquipoInscrito) lado).getEquipo());
			}
		}
		return equipos;
	}

	/**
	 * Jugadores alineados que todavía no tienen estadística en el partido.
	 */
	public List<JugadorEquipo> getJugadoresParaEstadistica(PartidoCompetencia partido) {
		List<JugadorEquipo> jugadores = new ArrayList<JugadorEquipo>();
		for (JugadorEquipo jugador : partido.getAlineados()) {
			if (!partido.tieneEstadisticaDe(jugador)) {
				jugadores.add(jugador);
			}
		}
		return jugadores;
	}

	// Acciones

	public Competencia crearCompetencia(String nombre, String entidad, int temporada, DeporteEquipo deporte,
			Categoria categoria, int nominaMinima, int amarillas, Formato formato) throws ClubException {
		Competencia competencia = this.gestorCompetencias.crearCompetencia(this.controlador.getUsuario(), nombre,
				entidad, temporada, deporte, categoria, nominaMinima, amarillas, formato);
		this.pLista.seleccionar(competencia);
		return competencia;
	}

	public EquipoExterno agregarRival(Competencia competencia, String nombre, String institucion, String grupo)
			throws ClubException {
		return this.gestorCompetencias.agregarRival(this.controlador.getUsuario(), competencia, nombre, institucion,
				grupo);
	}

	public EquipoInscrito inscribirEquipo(Competencia competencia, Equipo equipo, List<Integer> numeros, String grupo)
			throws ClubException {
		return this.gestorCompetencias.inscribirEquipo(this.controlador.getUsuario(), competencia, equipo.getNombre(),
				numeros, grupo);
	}

	public PartidoCompetencia programarPartido(Competencia competencia, String local, String visitante,
			LocalDate fecha, String escenario, String fase, Entrenador responsable) throws ClubException {
		return this.gestorCompetencias.programarPartido(this.controlador.getUsuario(), competencia, local, visitante,
				fecha, escenario, fase, responsable);
	}

	public void definirAlineacion(PartidoCompetencia partido, Equipo equipo, List<JugadorEquipo> jugadores)
			throws ClubException {
		this.controlador.getGestorDeportes().definirAlineacion(this.controlador.getUsuario(), partido, equipo,
				jugadores);
	}

	public void registrarResultado(PartidoCompetencia partido, int local, int visitante) throws ClubException {
		this.gestorCompetencias.registrarResultado(this.controlador.getUsuario(), partido, local, visitante);
	}

	public void registrarEstadistica(PartidoCompetencia partido, Estadistica estadistica) throws ClubException {
		this.gestorCompetencias.registrarEstadistica(this.controlador.getUsuario(), partido, estadistica.getJugador(),
				estadistica);
	}
}
