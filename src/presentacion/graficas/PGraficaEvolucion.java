package presentacion.graficas;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import modelo.competencias.Competencia;

/**
 * Gráfica complementaria de líneas: puntos acumulados de cada participante fecha por fecha
 * en una competencia. Muestra cómo cambió la tabla, algo que la tabla de posiciones sola no deja ver.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PGraficaEvolucion extends JPanel implements Observer, ActionListener {

	private FGraficas ventana;

	private JComboBox<Competencia> cCompetencia;
	private DefaultCategoryDataset datos;
	private JFreeChart grafica;

	public PGraficaEvolucion(FGraficas ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: filtro de competencia
		this.cCompetencia = new JComboBox<Competencia>();
		JPanel pFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pFiltros.add(new JLabel("Competencia"));
		pFiltros.add(this.cCompetencia);
		this.add(pFiltros, BorderLayout.NORTH);

		// CENTER: una línea por participante, con un punto en cada fecha
		this.datos = new DefaultCategoryDataset();
		this.grafica = ChartFactory.createLineChart("Evolución", "Fecha", "Puntos acumulados", this.datos);
		CategoryPlot plano = this.grafica.getCategoryPlot();
		LineAndShapeRenderer lineas = (LineAndShapeRenderer) plano.getRenderer();
		lineas.setDefaultShapesVisible(true);
		lineas.setAutoPopulateSeriesStroke(false);
		lineas.setDefaultStroke(new BasicStroke(2.5f));
		plano.setBackgroundPaint(Color.WHITE);
		plano.setRangeGridlinePaint(Color.LIGHT_GRAY);
		((NumberAxis) plano.getRangeAxis()).setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		plano.setNoDataMessage("La competencia no tiene partidos jugados");
		this.add(new ChartPanel(this.grafica), BorderLayout.CENTER);

		this.actualizar();
	}

	public void actualizar() {
		this.cCompetencia.removeActionListener(this);
		Competencia seleccionada = (Competencia) this.cCompetencia.getSelectedItem();
		this.cCompetencia.removeAllItems();
		for (Competencia competencia : this.ventana.getCompetencias()) {
			this.cCompetencia.addItem(competencia);
		}
		if (seleccionada != null) {
			this.cCompetencia.setSelectedItem(seleccionada);
		}
		this.cCompetencia.addActionListener(this);
		this.actualizarGrafica();
	}

	private void actualizarGrafica() {
		this.datos.clear();
		Competencia competencia = (Competencia) this.cCompetencia.getSelectedItem();
		if (competencia == null) {
			return;
		}
		this.grafica.setTitle("Puntos acumulados en " + competencia.getNombre() + " " + competencia.getTemporada());
		Map<String, Map<String, Integer>> evolucion = this.ventana.consultarEvolucionPuntos(competencia);
		for (String participante : evolucion.keySet()) {
			Map<String, Integer> puntos = evolucion.get(participante);
			for (String fecha : puntos.keySet()) {
				this.datos.addValue(puntos.get(fecha), participante, fecha);
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		this.actualizarGrafica();
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
