package presentacion;

import controlador.Controlador;
import modelo.usuarios.Entrenador;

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
		// Cada área devuelve su ventana cuando esté lista
		return null;
	}
}
