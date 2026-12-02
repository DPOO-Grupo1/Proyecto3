package presentacion.graficas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import logica.GestorDeportes;
import modelo.deportes.Equipo;

/**
 * Gráfica de pastel: victorias, empates y derrotas de un equipo en la temporada,
 * con todos los partidos, solo los internos o los de una competencia.
 */
@SuppressWarnings("serial")
public class PGraficaResultados extends PGraficaEquipo {

	private DefaultPieDataset<String> datos;
	private JFreeChart grafica;

	public PGraficaResultados(FGraficas ventana) {
		super(ventana);

		// CENTER: la gráfica; cuando cambia el dataset, JFreeChart la vuelve a pintar
		this.datos = new DefaultPieDataset<String>();
		this.grafica = ChartFactory.createPieChart("Resultados", this.datos, true, true, false);
		PiePlot<?> torta = (PiePlot<?>) this.grafica.getPlot();
		torta.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
		torta.setSectionPaint(GestorDeportes.VICTORIAS, new Color(76, 175, 80));
		torta.setSectionPaint(GestorDeportes.EMPATES, new Color(158, 158, 158));
		torta.setSectionPaint(GestorDeportes.DERROTAS, new Color(229, 57, 53));
		torta.setNoDataMessage("El equipo no tiene partidos jugados con este filtro");
		torta.setBackgroundPaint(Color.WHITE);
		this.add(new ChartPanel(this.grafica), BorderLayout.CENTER);

		this.actualizar();
	}

	@Override
	protected void actualizarGrafica() {
		this.datos.clear();
		Equipo equipo = this.getEquipo();
		if (equipo == null) {
			return;
		}
		this.grafica.setTitle("Resultados de " + equipo.getNombre() + " (" + this.describirPartidos() + ")");
		Map<String, Integer> resultados = this.ventana.consultarResultados(equipo, this.getCompetencia(),
				this.isSoloInternos());
		for (String resultado : resultados.keySet()) {
			// Las porciones en 0 no se dibujan
			if (resultados.get(resultado) > 0) {
				this.datos.setValue(resultado, resultados.get(resultado));
			}
		}
	}
}
