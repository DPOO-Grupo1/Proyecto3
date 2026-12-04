package presentacion.reportes;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.reportes.Periodo;
import modelo.reportes.ReporteDeportivo;
import presentacion.PFormulario;

/**
 * Reporte deportivo (RF34): asistencia a entrenamientos, resultados y ranking de un periodo.
 * Se genera cuando el administrador oprime Generar.
 */
@SuppressWarnings("serial")
public class PReporteDeportivo extends JPanel implements ActionListener {

	private FReportes ventana;

	private JComboBox<Periodo> cPeriodo;
	private JTextField tDesde;
	private JButton bGenerar;
	private JLabel lRango;
	private DefaultListModel<String> modelo;

	public PReporteDeportivo(FReportes ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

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

		this.modelo = new DefaultListModel<String>();
		this.add(new JScrollPane(new JList<String>(this.modelo)), BorderLayout.CENTER);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		this.modelo.clear();
		try {
			Periodo periodo = (Periodo) this.cPeriodo.getSelectedItem();
			LocalDate desde = PFormulario.leerFecha(this.tDesde, "La fecha de inicio");
			ReporteDeportivo reporte = this.ventana.generarReporteDeportivo(periodo, desde);
			this.lRango.setText("Del " + reporte.getDesde() + " al " + reporte.getHasta());
			for (String resultado : reporte.getResultados()) {
				this.modelo.addElement(resultado);
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}
}
