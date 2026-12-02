package presentacion.graficas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JLabel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.data.category.DefaultCategoryDataset;

import modelo.deportes.Equipo;

/**
 * Gráfica de barras: compara un dato de desempeño (goles, puntos, aces... según el deporte)
 * entre los jugadores de un equipo.
 */
@SuppressWarnings("serial")
public class PGraficaEstadisticas extends PGraficaEquipo {

	private JComboBox<String> cDato;
	private DefaultCategoryDataset datos;
	private JFreeChart grafica;

	public PGraficaEstadisticas(FGraficas ventana) {
		super(ventana);

		// Filtro extra: qué dato comparar; sus opciones dependen del deporte del equipo
		this.cDato = new JComboBox<String>();
		this.pFiltros.add(new JLabel("Dato"));
		this.pFiltros.add(this.cDato);

		this.datos = new DefaultCategoryDataset();
		this.grafica = ChartFactory.createBarChart("Estadísticas", "Jugador", "Total", this.datos);
		CategoryPlot plano = this.grafica.getCategoryPlot();
		plano.getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
		((NumberAxis) plano.getRangeAxis()).setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		plano.setNoDataMessage("El equipo no tiene jugadores activos");
		plano.setBackgroundPaint(Color.WHITE);
		plano.setRangeGridlinePaint(Color.LIGHT_GRAY);
		this.add(new ChartPanel(this.grafica), BorderLayout.CENTER);

		this.actualizar();
	}

	@Override
	protected void cargarOtrosFiltros() {
		this.cDato.removeActionListener(this);
		int anterior = this.cDato.getSelectedIndex();
		this.cDato.removeAllItems();
		Equipo equipo = this.getEquipo();
		if (equipo != null) {
			for (String dato : this.ventana.consultarNombresDatos(equipo)) {
				this.cDato.addItem(dato);
			}
		}
		if (anterior >= 0 && anterior < this.cDato.getItemCount()) {
			this.cDato.setSelectedIndex(anterior);
		}
		this.cDato.addActionListener(this);
	}

	@Override
	protected void actualizarGrafica() {
		this.datos.clear();
		Equipo equipo = this.getEquipo();
		int indiceDato = this.cDato.getSelectedIndex();
		if (equipo == null || indiceDato < 0) {
			return;
		}
		String dato = (String) this.cDato.getSelectedItem();
		this.grafica.setTitle(dato + " por jugador de " + equipo.getNombre() + " (" + this.describirPartidos() + ")");
		Map<String, Integer> totales = this.ventana.consultarDatoPorJugador(equipo, indiceDato, this.getCompetencia(),
				this.isSoloInternos());
		for (String jugador : totales.keySet()) {
			this.datos.addValue(totales.get(jugador), dato, jugador);
		}
	}
}
