package presentacion.entrenamiento;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JTabbedPane;

import controlador.Controlador;
import excepciones.ClubException;
import logica.GestorAcademias;
import logica.GestorEntrenamiento;
import modelo.academias.Disciplina;
import modelo.academias.EscenarioConjunto;
import modelo.academias.EstadisticaPractica;
import modelo.academias.Inscripcion;
import modelo.academias.Instalacion;
import modelo.academias.PartidoPractica;
import modelo.deportes.Equipo;
import modelo.entrenamiento.Convocatoria;
import modelo.entrenamiento.EstadoAsistencia;
import modelo.entrenamiento.SesionEntrenamiento;
import modelo.usuarios.Socio;
import presentacion.FArea;

/**
 * Entrenamientos del entrenador: planear sesiones individuales, grupales y de equipo, finalizarlas,
 * registrar asistencia y evaluaciones (HU-T01 a HU-T03), y registrar el resultado de los partidos
 * de práctica de las academias (HU-T10).
 * Las sesiones observan al gestor de entrenamiento y los partidos de práctica al de academias.
 */
@SuppressWarnings("serial")
public class FEntrenamientos extends FArea {

	private GestorEntrenamiento gestor;
	private GestorAcademias gestorAcademias;

	private JTabbedPane pestanas;
	private PSesiones pSesiones;
	private PPracticasSinResultado pPracticas;

	public FEntrenamientos(Controlador controlador) {
		super(controlador, "Entrenamientos");
		this.gestor = controlador.getGestorEntrenamiento();
		this.gestorAcademias = controlador.getGestorAcademias();
		this.pestanas = new JTabbedPane();

		this.pSesiones = new PSesiones(this);
		this.pestanas.addTab("Mis sesiones", this.pSesiones);
		this.observar(this.gestor, this.pSesiones);

		this.pPracticas = new PPracticasSinResultado(this);
		this.pestanas.addTab("Resultados de partidos de práctica", this.pPracticas);
		this.observar(this.gestorAcademias, this.pPracticas);

		this.add(this.pestanas);
		this.mostrar();
	}

	// Datos que piden los paneles

	public LocalDate getHoy() {
		return this.controlador.getClub().getFechaActual();
	}

	public List<SesionEntrenamiento> consultarMisSesiones() throws ClubException {
		return this.gestor.consultarMisSesiones(this.controlador.getUsuario());
	}

	public List<Disciplina> getDisciplinas() {
		return this.controlador.getClub().getDisciplinas();
	}

	public List<Instalacion> getInstalacionesDe(Disciplina disciplina) {
		return this.gestorAcademias.consultarInstalaciones(this.controlador.getUsuario(), disciplina.getNombre());
	}

	public List<Instalacion> getEscenariosConjunto() {
		List<Instalacion> escenarios = new ArrayList<Instalacion>();
		for (Instalacion instalacion : this.controlador.getClub().getInstalaciones()) {
			if (instalacion instanceof EscenarioConjunto) {
				escenarios.add(instalacion);
			}
		}
		return escenarios;
	}

	/**
	 * Los equipos que dirige el entrenador.
	 */
	public List<Equipo> getMisEquipos() {
		List<Equipo> mios = new ArrayList<Equipo>();
		for (Equipo equipo : this.controlador.getClub().getEquipos()) {
			if (equipo.getEntrenador() == this.controlador.getUsuario() && equipo.estaActivo()) {
				mios.add(equipo);
			}
		}
		return mios;
	}

	public List<Socio> getInscritos(Disciplina disciplina) {
		List<Socio> inscritos = new ArrayList<Socio>();
		for (Inscripcion inscripcion : disciplina.getInscripciones()) {
			inscritos.add(inscripcion.getSocio());
		}
		return inscritos;
	}

	public List<PartidoPractica> consultarPartidosSinResultado() throws ClubException {
		return this.gestorAcademias.consultarPartidosSinResultado(this.controlador.getUsuario());
	}

	// Acciones

	public SesionEntrenamiento planearSesion(Disciplina disciplina, Instalacion instalacion, LocalDate fecha,
			LocalTime hora, int duracion, List<Socio> convocados) throws ClubException {
		List<String> ids = new ArrayList<String>();
		for (Socio socio : convocados) {
			ids.add(socio.getSocioID());
		}
		return this.gestor.planearSesion(this.controlador.getUsuario(), disciplina.getNombre(), instalacion.getId(),
				fecha, hora, duracion, ids);
	}

	public SesionEntrenamiento planearSesionEquipo(Equipo equipo, Instalacion escenario, LocalDate fecha,
			LocalTime hora, int duracion) throws ClubException {
		return this.gestor.planearSesionEquipo(this.controlador.getUsuario(), equipo.getNombre(), escenario.getId(),
				fecha, hora, duracion);
	}

	public void finalizarSesion(SesionEntrenamiento sesion) throws ClubException {
		this.gestor.finalizarSesion(this.controlador.getUsuario(), sesion.getId());
	}

	public void registrarAsistencia(SesionEntrenamiento sesion, Convocatoria convocatoria, EstadoAsistencia estado)
			throws ClubException {
		this.gestor.registrarAsistencia(this.controlador.getUsuario(), sesion.getId(),
				convocatoria.getSocio().getSocioID(), estado.toString());
	}

	public void registrarEvaluacion(SesionEntrenamiento sesion, Convocatoria convocatoria, int nota,
			String comentario) throws ClubException {
		this.gestor.registrarEvaluacion(this.controlador.getUsuario(), sesion.getId(),
				convocatoria.getSocio().getSocioID(), nota, comentario);
	}

	public void registrarResultadoPractica(PartidoPractica partido, Map<Socio, EstadisticaPractica> estadisticas)
			throws ClubException {
		this.gestorAcademias.registrarResultadoPractica(this.controlador.getUsuario(), partido.getId(), estadisticas);
	}
}
