package presentacion.reportes;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.reportes.Periodo;
import modelo.reportes.ReporteFinanciero;
import presentacion.ModeloTabla;
import presentacion.PFormulario;

/**
 * Reporte financiero (RF34): ventas de tienda y cafetería (neto, impuesto y total) y mensualidades
 * de un día, una semana o un mes. Observa a los gestores de tienda y de reportes.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PReporteFinanciero extends JPanel implements Observer, ActionListener {

	private FReportes ventana;

	private JComboBox<Periodo> cPeriodo;
	private JTextField tDesde;
	private JButton bGenerar;
	private JLabel lRango;
	private ModeloTabla modelo;

	public PReporteFinanciero(FReportes ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: periodo y fecha de inicio. Por defecto, el mes actual
		JPanel pFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		this.cPeriodo = new JComboBox<Periodo>(Periodo.values());
		this.cPeriodo.setSelectedItem(Periodo.MENSUAL);
		this.tDesde = new JTextField(ventana.getFechaActual().withDayOfMonth(1).toString(), 10);
		this.bGenerar = new JButton("Generar");
		this.lRango = new JLabel();
		this.bGenerar.addActionListener(this);
		pFiltros.add(new JLabel("Periodo"));
		pFiltros.add(this.cPeriodo);
		pFiltros.add(new JLabel("Desde (aaaa-mm-dd)"));
		pFiltros.add(this.tDesde);
		pFiltros.add(this.bGenerar);
		pFiltros.add(this.lRango);
		this.add(pFiltros, BorderLayout.NORTH);

		// CENTER: una fila por rubro
		this.modelo = new ModeloTabla(new String[] { "Rubro", "Neto", "Impuesto", "Total" });
		this.add(new JScrollPane(new JTable(this.modelo)), BorderLayout.CENTER);

		this.generar();
	}

	private void generar() {
		this.modelo.limpiar();
		try {
			Periodo periodo = (Periodo) this.cPeriodo.getSelectedItem();
			LocalDate desde = PFormulario.leerFecha(this.tDesde, "La fecha de inicio");
			ReporteFinanciero reporte = this.ventana.generarReporteFinanciero(periodo, desde);
			this.lRango.setText("Del " + reporte.getDesde() + " al " + reporte.getHasta());

			this.modelo.agregarFila(new Object[] { "Tienda (IVA 19 %)", (long) reporte.getSubtotalTienda(),
					(long) reporte.getImpuestoTienda(), (long) reporte.getTotalTienda() });
			this.modelo.agregarFila(new Object[] { "Cafetería (impuesto al consumo 8 %)",
					(long) reporte.getSubtotalCafeteria(), (long) reporte.getImpuestoCafeteria(),
					(long) reporte.getTotalCafeteria() });
			this.modelo.agregarFila(new Object[] { "Mensualidades", (long) reporte.getTotalMensualidades(), 0,
					(long) reporte.getTotalMensualidades() });
			double total = reporte.getTotalTienda() + reporte.getTotalCafeteria() + reporte.getTotalMensualidades();
			this.modelo.agregarFila(new Object[] { "TOTAL", "", "", (long) total });
		} catch (ClubException e) {
			this.lRango.setText("");
			this.ventana.mostrarError(e);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		this.generar();
	}

	// Hubo una venta o un pago: se vuelve a generar con el mismo periodo
	@Override
	public void update(Observable o, Object arg) {
		this.generar();
	}
}
