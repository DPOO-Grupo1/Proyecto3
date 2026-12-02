package presentacion.deportes;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import controlador.Controlador;
import excepciones.DatoInvalidoException;
import excepciones.ReglaDeportivaException;
import logica.GestorCompetencias;
import modelo.competencias.Competencia;
import modelo.competencias.FilaClasificacion;
import modelo.competencias.FilaTabla;
import modelo.competencias.ParticipanteCompetencia;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.partidos.PartidoCompetencia;
import presentacion.FArea;

/**
 * Lo que comparten la ventana de competencias del administrador y la del socio (HU-S11 y HU-S12):
 * la lista de competencias con filtros y el detalle con tabla, partidos y clasificaciones.
 * Los dos paneles observan al gestor de competencias.
 */
@SuppressWarnings("serial")
public abstract class FConsultaCompetencias extends FArea {

	protected GestorCompetencias gestorCompetencias;
	protected PListaCompetencias pLista;
	protected PDetalleCompetencia pDetalle;

	public FConsultaCompetencias(Controlador controlador, String titulo) {
		super(controlador, titulo);
		this.gestorCompetencias = controlador.getGestorCompetencias();

		// WEST: competencias con filtros; CENTER: detalle de la seleccionada
		this.pLista = new PListaCompetencias(this);
		this.add(this.pLista, BorderLayout.WEST);
		this.observar(this.gestorCompetencias, this.pLista);

		this.pDetalle = new PDetalleCompetencia(this);
		this.add(this.pDetalle, BorderLayout.CENTER);
		this.observar(this.gestorCompetencias, this.pDetalle);
	}

	// Datos para los filtros

	public List<String> getNombresDeportes() {
		List<String> nombres = new ArrayList<String>();
		for (DeporteEquipo deporte : this.controlador.getClub().getDeportes()) {
			nombres.add(deporte.getNombre());
		}
		return nombres;
	}

	public List<String> getNombresCategorias() {
		List<String> nombres = new ArrayList<String>();
		for (Categoria categoria : this.controlador.getClub().getCategorias()) {
			nombres.add(categoria.getNombre());
		}
		return nombres;
	}

	// Consultas (null en un filtro = sin filtro)

	public List<Competencia> consultarCompetencias(String deporte, String categoria) {
		return this.gestorCompetencias.consultarCompetencias(this.controlador.getUsuario(), deporte, categoria);
	}

	public List<FilaTabla> consultarTabla(Competencia competencia, String grupo) throws DatoInvalidoException {
		return this.gestorCompetencias.consultarTabla(this.controlador.getUsuario(), competencia, grupo);
	}

	public List<ParticipanteCompetencia> consultarClasificados(Competencia competencia) {
		return this.gestorCompetencias.consultarClasificados(this.controlador.getUsuario(), competencia);
	}

	public List<FilaClasificacion> consultarGoleadores(Competencia competencia) throws ReglaDeportivaException {
		return this.gestorCompetencias.consultarGoleadores(this.controlador.getUsuario(), competencia);
	}

	public List<FilaClasificacion> consultarDestacados(Competencia competencia) {
		return this.gestorCompetencias.consultarDestacados(this.controlador.getUsuario(), competencia);
	}

	// Selección

	public void cambiarCompetencia(Competencia competencia) {
		this.pDetalle.mostrar(competencia);
	}

	public Competencia getCompetenciaSeleccionada() {
		return this.pLista.getSeleccionada();
	}

	public PartidoCompetencia getPartidoSeleccionado() {
		return this.pDetalle.getPartidoSeleccionado();
	}
}
