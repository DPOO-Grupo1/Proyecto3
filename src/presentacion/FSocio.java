package presentacion;

import controlador.Controlador;
import modelo.usuarios.Socio;
import presentacion.academias.FAcademiasSocio;
import presentacion.deportes.FDeportesSocio;
import presentacion.tienda.FTienda;
import presentacion.torneos.FTorneosJugador;

/**
 * Ventana principal del socio. Los participantes externos también entran aquí,
 * pero solo ven los torneos internos.
 */
@SuppressWarnings("serial")
public class FSocio extends FRol {

	public static final String DEPORTES = "Deportes y competencias";
	public static final String ACADEMIAS = "Academias y prácticas";
	public static final String TIENDA = "Tienda y cafetería";
	public static final String TORNEOS = "Torneos internos";

	public FSocio(Controlador controlador) {
		super(controlador, "Club Deportivo Séneca: socio");
	}

	@Override
	protected void crearAreas() {
		if (this.controlador.getUsuario() instanceof Socio) {
			this.agregarArea(DEPORTES);
			this.agregarArea(ACADEMIAS);
			this.agregarArea(TIENDA);
		}
		this.agregarArea(TORNEOS);
	}

	@Override
	protected FArea crearVentana(String area) {
		if (DEPORTES.equals(area)) {
			return new FDeportesSocio(this.controlador);
		}
		if (ACADEMIAS.equals(area)) {
			return new FAcademiasSocio(this.controlador);
		}
		if (TORNEOS.equals(area)) {
			return new FTorneosJugador(this.controlador);
		}
		if (TIENDA.equals(area)) {
			return new FTienda(this.controlador);
		}
		// Cada área devuelve su ventana cuando esté lista, por ejemplo: return new FTiendaSocio(this.controlador);
		return null;
	}
}
