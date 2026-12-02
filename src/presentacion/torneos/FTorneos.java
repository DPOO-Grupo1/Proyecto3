package presentacion.torneos;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import logica.GestorTorneos;
import modelo.torneos.EncuentroTorneo;
import modelo.torneos.EstadoTorneo;
import modelo.torneos.FilaTorneo;
import modelo.torneos.InscripcionTorneo;
import modelo.torneos.Torneo;
import presentacion.FArea;

/**
 * Lo que comparten la ventana de torneos del administrador y la de quien juega (HU-TI09):
 * la lista de torneos filtrada por estado y el detalle del seleccionado.
 * Los dos paneles observan al gestor de torneos.
 */
@SuppressWarnings("serial")
public abstract class FTorneos extends FArea {

	public static final String TODOS = "Todos";
	public static final String MIS_TORNEOS = "Mis torneos";

	protected GestorTorneos gestorTorneos;
	protected PListaTorneos pLista;
	protected PDetalleTorneo pDetalle;

	public FTorneos(Controlador controlador, String titulo, boolean conMisTorneos) {
		super(controlador, titulo);
		this.gestorTorneos = controlador.getGestorTorneos();

		// WEST: torneos; CENTER: detalle del seleccionado
		this.pLista = new PListaTorneos(this, this.crearFiltros(conMisTorneos));
		this.add(this.pLista, BorderLayout.WEST);
		this.observar(this.gestorTorneos, this.pLista);

		this.pDetalle = new PDetalleTorneo(this);
		this.add(this.pDetalle, BorderLayout.CENTER);
		this.observar(this.gestorTorneos, this.pDetalle);
	}

	private List<String> crearFiltros(boolean conMisTorneos) {
		List<String> filtros = new ArrayList<String>();
		filtros.add(TODOS);
		for (EstadoTorneo estado : EstadoTorneo.values()) {
			filtros.add(estado.toString());
		}
		if (conMisTorneos) {
			filtros.add(MIS_TORNEOS);
		}
		return filtros;
	}

	/**
	 * Los torneos que cumplen el filtro: todos, un estado o los míos.
	 */
	public List<Torneo> consultarTorneos(String filtro) {
		if (MIS_TORNEOS.equals(filtro)) {
			return this.gestorTorneos.consultarMisTorneos(this.controlador.getUsuario());
		}
		EstadoTorneo estado = null;
		for (EstadoTorneo candidato : EstadoTorneo.values()) {
			if (candidato.toString().equals(filtro)) {
				estado = candidato;
			}
		}
		return this.gestorTorneos.consultarTorneos(this.controlador.getUsuario(), estado);
	}

	public List<FilaTorneo> consultarPosiciones(Torneo torneo) {
		return this.gestorTorneos.consultarPosiciones(this.controlador.getUsuario(), torneo);
	}

	// Selección

	public void cambiarTorneo(Torneo torneo) {
		this.pDetalle.mostrar(torneo);
	}

	public Torneo getTorneoSeleccionado() {
		return this.pLista.getSeleccionado();
	}

	public InscripcionTorneo getInscripcionSeleccionada() {
		return this.pDetalle.getInscripcionSeleccionada();
	}

	public EncuentroTorneo getEncuentroSeleccionado() {
		return this.pDetalle.getEncuentroSeleccionado();
	}
}
