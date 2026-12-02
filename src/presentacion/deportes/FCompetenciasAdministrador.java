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
import modelo.competencias.Formato;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Estadistica;
import modelo.partidos.PartidoCompetencia;

/**
 * Competencias externas del administrador (HU-A17 a HU-A19 y el registro de resultados y estadísticas):
 * además de consultar, crea competencias, agrega rivales, inscribe equipos y programa partidos.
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

	/**
	 * Jugadores de las nóminas de los dos equipos que pueden jugar el partido.
	 */
	public List<JugadorEquipo> getJugadoresHabilitados(PartidoCompetencia partido) {
		List<JugadorEquipo> nomina = new ArrayList<JugadorEquipo>();
		nomina.addAll(partido.getLocal().getNomina());
		nomina.addAll(partido.getVisitante().getNomina());
		return PEstadistica.habilitados(nomina, partido);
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
			LocalDate fecha, String escenario, String fase) throws ClubException {
		return this.gestorCompetencias.programarPartido(this.controlador.getUsuario(), competencia, local, visitante,
				fecha, escenario, fase);
	}

	public void registrarResultado(PartidoCompetencia partido, int local, int visitante) throws ClubException {
		this.gestorCompetencias.registrarResultado(this.controlador.getUsuario(), partido, local, visitante);
	}

	public void registrarEstadistica(PartidoCompetencia partido, Estadistica estadistica) throws ClubException {
		this.gestorCompetencias.registrarEstadistica(this.controlador.getUsuario(), partido, estadistica.getJugador(),
				estadistica);
	}
}
