package presentacion.graficas;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import excepciones.ClubException;
import modelo.academias.Disciplina;
import modelo.usuarios.Socio;

/**
 * Gráfica de líneas: evolución del ELO de un jugador de academia, partido por partido.
 * Los filtros son la disciplina y el jugador (solo los inscritos en esa disciplina).
 * Observa al gestor de academias: cuando el entrenador registra un resultado, la línea crece sola.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PGraficaELO extends JPanel implements Observer, ActionListener {

	private FGraficas ventana;

	private JComboBox<Disciplina> cDisciplina;
	private JComboBox<Socio> cJugador;
	private DefaultCategoryDataset datos;
	private JFreeChart grafica;

	public PGraficaELO(FGraficas ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: filtros de disciplina y jugador
		this.cDisciplina = new JComboBox<Disciplina>();
		for (Disciplina disciplina : ventana.getDisciplinas()) {
			this.cDisciplina.addItem(disciplina);
		}
		this.cJugador = new JComboBox<Socio>();
		JPanel pFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pFiltros.add(new JLabel("Disciplina"));
		pFiltros.add(this.cDisciplina);
		pFiltros.add(new JLabel("Jugador"));
		pFiltros.add(this.cJugador);
		this.add(pFiltros, BorderLayout.NORTH);

		// CENTER: una línea con un punto por partido
		this.datos = new DefaultCategoryDataset();
		this.grafica = ChartFactory.createLineChart("Evolución del ELO", "Partido", "ELO", this.datos);
		CategoryPlot plano = this.grafica.getCategoryPlot();
		LineAndShapeRenderer lineas = (LineAndShapeRenderer) plano.getRenderer();
		lineas.setDefaultShapesVisible(true);
		lineas.setSeriesStroke(0, new BasicStroke(2.5f));
		plano.setBackgroundPaint(Color.WHITE);
		plano.setRangeGridlinePaint(Color.LIGHT_GRAY);
		// El eje no empieza en 0: así se notan los cambios de 10 o 20 puntos
		NumberAxis ejeELO = (NumberAxis) plano.getRangeAxis();
		ejeELO.setAutoRangeIncludesZero(false);
		ejeELO.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		plano.getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
		plano.setNoDataMessage("Escoja un jugador inscrito en la disciplina");
		this.add(new ChartPanel(this.grafica), BorderLayout.CENTER);

		this.cDisciplina.addActionListener(this);
		this.cJugador.addActionListener(this);
		this.actualizar();
	}

	/**
	 * Recarga los jugadores de la disciplina (conservando el elegido) y la gráfica.
	 */
	public void actualizar() {
		this.cJugador.removeActionListener(this);
		Socio elegido = (Socio) this.cJugador.getSelectedItem();
		this.cJugador.removeAllItems();
		Disciplina disciplina = (Disciplina) this.cDisciplina.getSelectedItem();
		if (disciplina != null) {
			List<Socio> inscritos = this.ventana.getInscritos(disciplina);
			for (Socio socio : inscritos) {
				this.cJugador.addItem(socio);
			}
			if (elegido != null && inscritos.contains(elegido)) {
				this.cJugador.setSelectedItem(elegido);
			}
		}
		this.cJugador.addActionListener(this);
		this.actualizarGrafica();
	}

	private void actualizarGrafica() {
		this.datos.clear();
		Socio socio = (Socio) this.cJugador.getSelectedItem();
		Disciplina disciplina = (Disciplina) this.cDisciplina.getSelectedItem();
		if (socio == null || disciplina == null) {
			return;
		}
		String jugador = socio.getNombreCompleto();
		this.grafica.setTitle("ELO de " + jugador + " en " + disciplina.getNombre());
		try {
			Map<String, Integer> evolucion = this.ventana.consultarEvolucionELO(socio, disciplina);
			for (String partido : evolucion.keySet()) {
				this.datos.addValue(evolucion.get(partido), jugador, partido);
			}
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.cDisciplina) {
			this.actualizar();
		} else if (e.getSource() == this.cJugador) {
			this.actualizarGrafica();
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
