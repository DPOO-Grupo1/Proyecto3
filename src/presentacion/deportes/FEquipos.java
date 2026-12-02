package presentacion.deportes;

import java.awt.BorderLayout;
import java.util.List;

import controlador.Controlador;
import logica.GestorDeportes;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import presentacion.FArea;

/**
 * Lo que comparten la ventana de equipos del administrador y la del entrenador:
 * la lista de equipos y el detalle del seleccionado. Los dos paneles observan al gestor de deportes.
 * Cada ventana decide qué equipos muestra.
 */
@SuppressWarnings("serial")
public abstract class FEquipos extends FArea {

	protected GestorDeportes gestor;
	protected PListaEquipos pLista;
	protected PDetalleEquipo pDetalle;

	public FEquipos(Controlador controlador, String titulo) {
		super(controlador, titulo);
		this.gestor = controlador.getGestorDeportes();

		// WEST: lista de equipos; CENTER: detalle del seleccionado
		this.pLista = new PListaEquipos(this);
		this.add(this.pLista, BorderLayout.WEST);
		this.observar(this.gestor, this.pLista);

		this.pDetalle = new PDetalleEquipo();
		this.add(this.pDetalle, BorderLayout.CENTER);
		this.observar(this.gestor, this.pDetalle);
	}

	/**
	 * Los equipos que muestra la lista.
	 */
	public abstract List<Equipo> getEquipos();

	public Equipo getEquipoSeleccionado() {
		return this.pLista.getSeleccionado();
	}

	public JugadorEquipo getJugadorSeleccionado() {
		return this.pDetalle.getJugadorSeleccionado();
	}

	public void cambiarEquipo(Equipo equipo) {
		this.pDetalle.mostrar(equipo);
	}
}
