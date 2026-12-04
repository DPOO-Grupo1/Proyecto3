package presentacion.graficas;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JTabbedPane;

import controlador.Controlador;
import excepciones.ClubException;
import excepciones.PermisoDenegadoException;
import logica.GestorCompetencias;
import logica.GestorDeportes;
import logica.GestorReportes;
import logica.GestorTienda;
import modelo.academias.Disciplina;
import modelo.academias.Inscripcion;
import modelo.competencias.Competencia;
import modelo.deportes.Equipo;
import modelo.usuarios.Socio;
import presentacion.FArea;

/**
 * Gráficas del club para el administrador. Cada gráfica va en una pestaña y observa a los gestores
 * de donde saca sus datos: cuando algo cambia, la gráfica se recalcula sola.
 * Los datos los calculan los gestores; los paneles solo los dibujan con JFreeChart.
 */
@SuppressWarnings("serial")
public class FGraficas extends FArea {

	private GestorDeportes gestorDeportes;
	private GestorCompetencias gestorCompetencias;
	private GestorTienda gestorTienda;
	private GestorReportes gestorReportes;

	private JTabbedPane pestanas;
	private PGraficaResultados pResultados;
	private PGraficaEstadisticas pEstadisticas;
	private PGraficaEvolucion pEvolucion;
	private PGraficaELO pELO;
	private PGraficaIngresos pIngresos;

	public FGraficas(Controlador controlador) {
		super(controlador, "Gráficas del club");
		this.gestorDeportes = controlador.getGestorDeportes();
		this.gestorCompetencias = controlador.getGestorCompetencias();
		this.gestorTienda = controlador.getGestorTienda();
		this.gestorReportes = controlador.getGestorReportes();
		this.pestanas = new JTabbedPane();

		// Pastel: resultados de un equipo. Los partidos pueden ser internos o de competencia
		this.pResultados = new PGraficaResultados(this);
		this.pestanas.addTab("Resultados de un equipo", this.pResultados);
		this.observar(this.gestorDeportes, this.pResultados);
		this.observar(this.gestorCompetencias, this.pResultados);

		// Barras: un dato de cada jugador de un equipo
		this.pEstadisticas = new PGraficaEstadisticas(this);
		this.pestanas.addTab("Estadísticas por jugador", this.pEstadisticas);
		this.observar(this.gestorDeportes, this.pEstadisticas);
		this.observar(this.gestorCompetencias, this.pEstadisticas);

		// Líneas (gráfica complementaria): puntos acumulados en una competencia
		this.pEvolucion = new PGraficaEvolucion(this);
		this.pestanas.addTab("Evolución de una competencia", this.pEvolucion);
		this.observar(this.gestorCompetencias, this.pEvolucion);

		// Líneas: evolución del ELO de un jugador de academia, partido por partido
		this.pELO = new PGraficaELO(this);
		this.pestanas.addTab("Evolución del ELO", this.pELO);
		this.observar(this.controlador.getGestorAcademias(), this.pELO);

		// Barras: ingresos de tienda, cafetería y mensualidades en 5 días.
		// Cambian con cada venta (GestorTienda) y con cada mensualidad (GestorReportes)
		this.pIngresos = new PGraficaIngresos(this);
		this.pestanas.addTab("Ingresos por rubro", this.pIngresos);
		this.observar(this.gestorTienda, this.pIngresos);
		this.observar(this.gestorReportes, this.pIngresos);

		// Las gráficas de las otras áreas se agregan aquí con addTab y observar

		this.add(this.pestanas, BorderLayout.CENTER);
		this.mostrar();
	}

	// Datos que piden los paneles

	public List<Equipo> getEquipos() {
		return this.controlador.getClub().getEquipos();
	}

	public List<Competencia> getCompetencias() {
		return this.controlador.getClub().getCompetencias();
	}

	/**
	 * Competencias del deporte y la categoría del equipo, para el filtro de partidos.
	 */
	public List<Competencia> getCompetenciasPara(Equipo equipo) {
		List<Competencia> competencias = new ArrayList<Competencia>();
		for (Competencia competencia : this.getCompetencias()) {
			if (competencia.getDeporte() == equipo.getDeporte() && competencia.getCategoria() == equipo.getCategoria()) {
				competencias.add(competencia);
			}
		}
		return competencias;
	}

	public Map<String, Integer> consultarResultados(Equipo equipo, Competencia competencia, boolean soloInternos) {
		return this.gestorDeportes.consultarResultados(this.controlador.getUsuario(), equipo, competencia,
				soloInternos);
	}

	public String[] consultarNombresDatos(Equipo equipo) {
		return this.gestorDeportes.consultarNombresDatos(equipo);
	}

	public Map<String, Integer> consultarDatoPorJugador(Equipo equipo, int indiceDato, Competencia competencia,
			boolean soloInternos) {
		return this.gestorDeportes.consultarDatoPorJugador(this.controlador.getUsuario(), equipo, indiceDato,
				competencia, soloInternos);
	}

	public List<Disciplina> getDisciplinas() {
		return this.controlador.getClub().getDisciplinas();
	}

	/**
	 * Socios inscritos en la disciplina, para el filtro de jugador de la gráfica del ELO.
	 */
	public List<Socio> getInscritos(Disciplina disciplina) {
		List<Socio> inscritos = new ArrayList<Socio>();
		for (Inscripcion inscripcion : disciplina.getInscripciones()) {
			inscritos.add(inscripcion.getSocio());
		}
		return inscritos;
	}

	public Map<String, Integer> consultarEvolucionELO(Socio socio, Disciplina disciplina) throws ClubException {
		return this.controlador.getGestorAcademias().consultarEvolucionELO(this.controlador.getUsuario(),
				socio.getSocioID(), disciplina.getNombre());
	}

	public Map<String, Map<String, Integer>> consultarEvolucionPuntos(Competencia competencia) {
		return this.gestorCompetencias.consultarEvolucionPuntos(this.controlador.getUsuario(), competencia);
	}

	public LocalDate getFechaActual() {
		return this.controlador.getClub().getFechaActual();
	}

	public Map<String, Double> consultarIngresosPorRubro(LocalDate desde, LocalDate hasta)
			throws PermisoDenegadoException {
		return this.gestorReportes.consultarIngresosPorRubro(this.controlador.getUsuario(), desde, hasta);
	}
}
