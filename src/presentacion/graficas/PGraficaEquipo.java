package presentacion.graficas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import modelo.competencias.Competencia;
import modelo.deportes.Equipo;

/**
 * Lo que comparten las gráficas de un equipo: los filtros de equipo y de partidos
 * (todos, solo internos o los de una competencia). Cada subclase dibuja su gráfica en actualizarGrafica.
 */
@SuppressWarnings({ "serial", "deprecation" })
public abstract class PGraficaEquipo extends JPanel implements Observer, ActionListener {

	protected static final String TODOS = "Todos los partidos";
	protected static final String INTERNOS = "Solo partidos internos";

	protected FGraficas ventana;
	protected JPanel pFiltros;
	protected JComboBox<Equipo> cEquipo;
	// Tiene textos y competencias, por eso es de Object
	protected JComboBox<Object> cPartidos;

	public PGraficaEquipo(FGraficas ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: filtros
		this.cEquipo = new JComboBox<Equipo>();
		this.cPartidos = new JComboBox<Object>();
		this.pFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		this.pFiltros.add(new JLabel("Equipo"));
		this.pFiltros.add(this.cEquipo);
		this.pFiltros.add(new JLabel("Partidos"));
		this.pFiltros.add(this.cPartidos);
		this.add(this.pFiltros, BorderLayout.NORTH);
	}

	/**
	 * Recarga los filtros (pudo aparecer un equipo o una competencia) y vuelve a dibujar.
	 * Mientras se llenan los combos se quita el listener, para no dibujar varias veces.
	 */
	public void actualizar() {
		this.escucharFiltros(false);
		Equipo seleccionado = this.getEquipo();
		this.cEquipo.removeAllItems();
		for (Equipo equipo : this.ventana.getEquipos()) {
			this.cEquipo.addItem(equipo);
		}
		if (seleccionado != null) {
			this.cEquipo.setSelectedItem(seleccionado);
		}
		this.cargarPartidos();
		this.cargarOtrosFiltros();
		this.escucharFiltros(true);
		this.actualizarGrafica();
	}

	private void cargarPartidos() {
		Object anterior = this.cPartidos.getSelectedItem();
		this.cPartidos.removeAllItems();
		this.cPartidos.addItem(TODOS);
		this.cPartidos.addItem(INTERNOS);
		Equipo equipo = this.getEquipo();
		if (equipo != null) {
			for (Competencia competencia : this.ventana.getCompetenciasPara(equipo)) {
				this.cPartidos.addItem(competencia);
			}
		}
		if (anterior != null) {
			this.cPartidos.setSelectedItem(anterior);
		}
	}

	private void escucharFiltros(boolean escuchar) {
		if (escuchar) {
			this.cEquipo.addActionListener(this);
			this.cPartidos.addActionListener(this);
		} else {
			this.cEquipo.removeActionListener(this);
			this.cPartidos.removeActionListener(this);
		}
	}

	/**
	 * Filtros propios de la subclase que dependen del equipo. Por defecto no hay.
	 */
	protected void cargarOtrosFiltros() {
	}

	/**
	 * Pide los datos a la ventana con los filtros elegidos y los pone en el dataset de la gráfica.
	 */
	protected abstract void actualizarGrafica();

	// Valores de los filtros

	protected Equipo getEquipo() {
		return (Equipo) this.cEquipo.getSelectedItem();
	}

	protected Competencia getCompetencia() {
		Object elegido = this.cPartidos.getSelectedItem();
		return elegido instanceof Competencia ? (Competencia) elegido : null;
	}

	protected boolean isSoloInternos() {
		return INTERNOS.equals(this.cPartidos.getSelectedItem());
	}

	protected String describirPartidos() {
		Competencia competencia = this.getCompetencia();
		if (competencia != null) {
			return competencia.getNombre() + " " + competencia.getTemporada();
		}
		return this.isSoloInternos() ? "partidos internos" : "todos los partidos";
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		// Si cambia el equipo, cambian sus competencias y los demás filtros
		if (e.getSource() == this.cEquipo) {
			this.escucharFiltros(false);
			this.cargarPartidos();
			this.cargarOtrosFiltros();
			this.escucharFiltros(true);
		}
		this.actualizarGrafica();
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
