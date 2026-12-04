package presentacion;

import controlador.Controlador;
import presentacion.academias.FAcademiasAdministrador;
import presentacion.deportes.FCompetenciasAdministrador;
import presentacion.deportes.FEquiposAdministrador;
import presentacion.graficas.FGraficas;
import presentacion.personal.FPersonal;
import presentacion.reportes.FReportes;
import presentacion.tienda.FInventario;
import presentacion.torneos.FTorneosAdministrador;

/**
 * Ventana principal del administrador.
 */
@SuppressWarnings("serial")
public class FAdministrador extends FRol {

	public static final String EQUIPOS = "Equipos y jugadores";
	public static final String COMPETENCIAS = "Competencias externas";
	public static final String ACADEMIAS = "Academias y reservas";
	public static final String INVENTARIO = "Inventario de tienda y cafetería";
	public static final String PERSONAL = "Turnos y sugerencias del personal";
	public static final String REPORTES = "Reportes y mensualidades";
	public static final String TORNEOS = "Torneos internos";
	public static final String GRAFICAS = "Gráficas del club";

	public FAdministrador(Controlador controlador) {
		super(controlador, "Club Deportivo Séneca: administrador");
	}

	@Override
	protected void crearAreas() {
		this.agregarArea(EQUIPOS);
		this.agregarArea(COMPETENCIAS);
		this.agregarArea(ACADEMIAS);
		this.agregarArea(INVENTARIO);
		this.agregarArea(PERSONAL);
		this.agregarArea(REPORTES);
		this.agregarArea(TORNEOS);
		this.agregarArea(GRAFICAS);
	}

	@Override
	protected FArea crearVentana(String area) {
		if (EQUIPOS.equals(area)) {
			return new FEquiposAdministrador(this.controlador);
		}
		if (COMPETENCIAS.equals(area)) {
			return new FCompetenciasAdministrador(this.controlador);
		}
		if (ACADEMIAS.equals(area)) {
			return new FAcademiasAdministrador(this.controlador);
		}
		if (TORNEOS.equals(area)) {
			return new FTorneosAdministrador(this.controlador);
		}
		if (GRAFICAS.equals(area)) {
			return new FGraficas(this.controlador);
		}
		// Las demás áreas devuelven su ventana cuando esté lista
		if (INVENTARIO.equals(area)) {
			return new FInventario(this.controlador);
		}
		if (REPORTES.equals(area)) {
			return new FReportes(this.controlador);
		}
		if (PERSONAL.equals(area)) {
			return new FPersonal(this.controlador);
		}
		
		return null;
	}
}
