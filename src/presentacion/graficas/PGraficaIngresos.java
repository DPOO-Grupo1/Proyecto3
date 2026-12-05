package presentacion.graficas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.data.category.DefaultCategoryDataset;

import excepciones.ClubException;

/**
 * Gráfica de barras: ingresos sin impuestos de tienda, cafetería y mensualidades
 * en un rango de 5 días. Se puede ver día por día o el total de los 5 días por rubro.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PGraficaIngresos extends JPanel implements Observer, ActionListener {

	public static final int DIAS = 5;
	private static final String POR_DIA = "Día por día";
	private static final String TOTAL = "Total de los 5 días";

	private FGraficas ventana;

	private JTextField tDesde;
	private JLabel lHasta;
	private JComboBox<String> cVista;
	private JButton bVer;

	private DefaultCategoryDataset datos;
	private JFreeChart grafica;

	public PGraficaIngresos(FGraficas ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: filtros. Por defecto, los 5 días que terminan en el último día con ingresos
		this.tDesde = new JTextField(this.desdePorDefecto().toString(), 10);
		this.lHasta = new JLabel();
		this.cVista = new JComboBox<String>();
		this.cVista.addItem(POR_DIA);
		this.cVista.addItem(TOTAL);
		this.bVer = new JButton("Ver");

		JPanel pFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pFiltros.add(new JLabel("Desde (aaaa-mm-dd)"));
		pFiltros.add(this.tDesde);
		pFiltros.add(this.lHasta);
		pFiltros.add(new JLabel("Vista"));
		pFiltros.add(this.cVista);
		pFiltros.add(this.bVer);
		this.add(pFiltros, BorderLayout.NORTH);

		this.bVer.addActionListener(this);
		this.tDesde.addActionListener(this);
		this.cVista.addActionListener(this);

		// CENTER: la gráfica
		this.datos = new DefaultCategoryDataset();
		this.grafica = ChartFactory.createBarChart("Ingresos sin impuestos", "Día", "Pesos", this.datos);
		CategoryPlot plano = this.grafica.getCategoryPlot();
		plano.setNoDataMessage("No hay ingresos en esos días");
		plano.setBackgroundPaint(Color.WHITE);
		plano.setRangeGridlinePaint(Color.LIGHT_GRAY);
		this.add(new ChartPanel(this.grafica), BorderLayout.CENTER);

		this.actualizarGrafica();
	}

	/**
	 * Fecha inicial del filtro al abrir la gráfica. Si en los últimos 5 días no hubo ingresos,
	 * busca hacia atrás (hasta un año) el último día con ingresos, para que la gráfica no abra vacía.
	 * Los datos los sigue calculando el gestor: aquí solo se escoge qué rango mostrar.
	 */
	private LocalDate desdePorDefecto() {
		LocalDate hoy = this.ventana.getFechaActual();
		try {
			for (int atras = 0; atras < 365; atras++) {
				LocalDate dia = hoy.minusDays(atras);
				Map<String, Double> ingresos = this.ventana.consultarIngresosPorRubro(dia, dia);
				double total = 0;
				for (Double valor : ingresos.values()) {
					total += valor;
				}
				if (total > 0) {
					return dia.minusDays(DIAS - 1);
				}
			}
		} catch (ClubException e) {
			// Sin permiso o sin datos: se queda con los últimos 5 días
		}
		return hoy.minusDays(DIAS - 1);
	}

	/**
	 * Hubo una venta o se registró una mensualidad: se vuelve a dibujar con los mismos filtros.
	 */
	@Override
	public void update(Observable o, Object arg) {
		this.actualizarGrafica();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		this.actualizarGrafica();
	}

	private void actualizarGrafica() {
		this.datos.clear();
		LocalDate desde;
		try {
			desde = LocalDate.parse(this.tDesde.getText().trim());
		} catch (DateTimeParseException e) {
			this.lHasta.setText("Fecha inválida");
			return;
		}
		LocalDate hasta = desde.plusDays(DIAS - 1);
		this.lHasta.setText("hasta " + hasta);

		try {
			if (TOTAL.equals(this.cVista.getSelectedItem())) {
				// Una barra por rubro con el total de los 5 días
				this.grafica.getCategoryPlot().getDomainAxis().setLabel("Rubro");
				Map<String, Double> ingresos = this.ventana.consultarIngresosPorRubro(desde, hasta);
				for (String rubro : ingresos.keySet()) {
					this.datos.addValue(ingresos.get(rubro), "Total", rubro);
				}
			} else {
				// Un grupo de barras por día: el método del gestor se llama con un rango de un solo día
				this.grafica.getCategoryPlot().getDomainAxis().setLabel("Día");
				for (int i = 0; i < DIAS; i++) {
					LocalDate dia = desde.plusDays(i);
					Map<String, Double> ingresos = this.ventana.consultarIngresosPorRubro(dia, dia);
					for (String rubro : ingresos.keySet()) {
						this.datos.addValue(ingresos.get(rubro), rubro, dia.toString());
					}
				}
			}
			this.grafica.setTitle("Ingresos sin impuestos del " + desde + " al " + hasta);
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
	}
}
