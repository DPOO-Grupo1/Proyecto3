package presentacion;

import controlador.Controlador;
import modelo.usuarios.Entrenador;
import presentacion.deportes.FEquiposEntrenador;
import presentacion.entrenamiento.FEntrenamientos;
import presentacion.personal.FTurnosEmpleado;
import presentacion.tienda.FTienda;
import presentacion.torneos.FTorneosJugador;

/**
 * Ventana principal de los empleados. Los entrenadores ven además sus equipos y entrenamientos.
 */
@SuppressWarnings("serial")
public class FEmpleado extends FRol {

	public static final String EQUIPOS = "Equipos y partidos internos";
	public static final String ENTRENAMIENTOS = "Entrenamientos";
	public static final String TIENDA = "Tienda y cafetería";
	public static final String TURNOS = "Turnos y sugerencias";
	public static final String TORNEOS = "Torneos internos";

	public FEmpleado(Controlador controlador) {
		super(controlador, "Club Deportivo Séneca: empleado");
	}

	@Override
	protected void crearAreas() {
		if (this.controlador.getUsuario() instanceof Entrenador) {
			this.agregarArea(EQUIPOS);
			this.agregarArea(ENTRENAMIENTOS);
		}
		this.agregarArea(TIENDA);
		this.agregarArea(TURNOS);
		this.agregarArea(TORNEOS);
	}

	@Override
	protected FArea crearVentana(String area) {
		if (EQUIPOS.equals(area)) {
			return new FEquiposEntrenador(this.controlador);
		}
		if (ENTRENAMIENTOS.equals(area)) {
			return new FEntrenamientos(this.controlador);
		}
		if (TORNEOS.equals(area)) {
			return new FTorneosJugador(this.controlador);
		}
		
		if (TIENDA.equals(area)) {
			return new FTienda(this.controlador);
		}
		if (TURNOS.equals(area)) {
			return new FTurnosEmpleado(this.controlador);
		}
		// Cada área devuelve su ventana cuando esté lista
		return null;
	}
}
