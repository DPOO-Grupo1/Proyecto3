package presentacion.reportes;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import excepciones.ClubException;
import excepciones.DatoInvalidoException;
import modelo.reportes.Mensualidad;
import modelo.usuarios.Socio;
import presentacion.ModeloTabla;
import presentacion.PFormulario;

/**
 * Registro de mensualidades (RF35): arriba el formulario de pago y abajo los pagos de todos los socios.
 * Observa al gestor de reportes: después de registrar un pago, la tabla se recarga sola.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMensualidades extends JPanel implements Observer, ActionListener {

	private FReportes ventana;

	private JComboBox<Socio> cSocio;
	private JTextField tPeriodo;
	private JTextField tValor;
	private JButton bRegistrar;
	private ModeloTabla modelo;

	public PMensualidades(FReportes ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: formulario de pago
		JPanel pPago = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pPago.setBorder(BorderFactory.createTitledBorder("Registrar el pago de una mensualidad"));
		this.cSocio = new JComboBox<Socio>();
		for (Socio socio : ventana.getSocios()) {
			this.cSocio.addItem(socio);
		}
		this.tPeriodo = new JTextField(YearMonth.from(ventana.getFechaActual()).toString(), 7);
		this.tValor = new JTextField("150000", 8);
		this.bRegistrar = new JButton("Registrar pago");
		this.bRegistrar.addActionListener(this);
		pPago.add(new JLabel("Socio"));
		pPago.add(this.cSocio);
		pPago.add(new JLabel("Mes (aaaa-mm)"));
		pPago.add(this.tPeriodo);
		pPago.add(new JLabel("Valor"));
		pPago.add(this.tValor);
		pPago.add(this.bRegistrar);
		this.add(pPago, BorderLayout.NORTH);

		// CENTER: pagos registrados
		this.modelo = new ModeloTabla(new String[] { "Socio", "Id", "Mes", "Valor", "Fecha de pago", "Al día" });
		JScrollPane scroll = new JScrollPane(new JTable(this.modelo));
		scroll.setBorder(BorderFactory.createTitledBorder("Pagos registrados"));
		this.add(scroll, BorderLayout.CENTER);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		for (Socio socio : this.ventana.getSocios()) {
			String alDia = socio.estaAlDia(this.ventana.getFechaActual()) ? "Sí" : "No";
			for (Mensualidad mensualidad : socio.getMensualidades()) {
				this.modelo.agregarFila(new Object[] { socio.getNombreCompleto(), socio.getSocioID(),
						mensualidad.getPeriodo(), (long) mensualidad.getValor(), mensualidad.getFechaPago(), alDia });
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			Socio socio = (Socio) this.cSocio.getSelectedItem();
			YearMonth periodo = this.leerPeriodo();
			double valor = PFormulario.leerDecimal(this.tValor, "El valor");
			Mensualidad mensualidad = this.ventana.registrarPago(socio, periodo, valor);
			this.ventana.mostrarMensaje(socio.getNombreCompleto() + " pagó " + mensualidad.getPeriodo() + " por $"
					+ (long) mensualidad.getValor() + " y quedó al día");
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	private YearMonth leerPeriodo() throws DatoInvalidoException {
		try {
			return YearMonth.parse(this.tPeriodo.getText().trim());
		} catch (DateTimeParseException e) {
			throw new DatoInvalidoException("El mes debe tener el formato AAAA-MM, por ejemplo 2026-12");
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
