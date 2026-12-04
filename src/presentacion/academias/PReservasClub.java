package presentacion.academias;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.academias.Reserva;
import presentacion.ModeloTabla;
import presentacion.PFormulario;

/**
 * Reservas del club para el administrador. Con la fecha vacía se ven todas.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PReservasClub extends JPanel implements Observer, ActionListener {

	private FAcademiasAdministrador ventana;

	private JTextField tFecha;
	private JButton bFiltrar;
	private ModeloTabla modelo;

	public PReservasClub(FAcademiasAdministrador ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: filtro de fecha
		JPanel pFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		this.tFecha = new JTextField(10);
		this.bFiltrar = new JButton("Filtrar");
		this.bFiltrar.addActionListener(this);
		pFiltro.add(new JLabel("Fecha (AAAA-MM-DD, vacía para ver todas)"));
		pFiltro.add(this.tFecha);
		pFiltro.add(this.bFiltrar);
		this.add(pFiltro, BorderLayout.NORTH);

		// CENTER: reservas
		this.modelo = new ModeloTabla(
				new String[] { "Id", "Titular", "Instalación", "Fecha", "Horario", "Modalidad", "Estado", "Partido" });
		JTable tabla = new JTable(this.modelo);
		ModeloTabla.ajustarAnchos(tabla, new int[] { 40, 160, 170, 90, 100, 90, 90, 70 });
		this.add(new JScrollPane(tabla), BorderLayout.CENTER);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		try {
			LocalDate fecha = null;
			if (!this.tFecha.getText().trim().isEmpty()) {
				fecha = PFormulario.leerFecha(this.tFecha, "La fecha");
			}
			for (Reserva reserva : this.ventana.consultarReservas(fecha)) {
				this.modelo.agregarFila(new Object[] { reserva.getId(), reserva.getTitular().getNombreCompleto(),
						reserva.getInstalacion().getNombre(), reserva.getFecha(),
						reserva.getHoraInicio() + " - " + reserva.getHoraFin(), reserva.getModalidad(), reserva.getEstado(),
						reserva.getPartido() == null ? "" : reserva.getPartido().getId() });
			}
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.bFiltrar) {
			this.actualizar();
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
