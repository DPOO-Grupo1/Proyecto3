package presentacion.personal;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DayOfWeek;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.personal.HorarioAtencion;
import modelo.personal.SolicitudCambioTurno;
import modelo.personal.Turno;
import presentacion.PFormulario;

/**
 * Turnos del empleado y sus solicitudes de cambio (RF18, RF19).
 * Observa al gestor de personal: si piden un cambio o el administrador lo resuelve, las listas se recargan.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMisTurnos extends JPanel implements Observer, ActionListener {

	private FTurnosEmpleado ventana;

	private DefaultListModel<Turno> modeloTurnos;
	private JList<Turno> liTurnos;
	private DefaultListModel<SolicitudCambioTurno> modeloSolicitudes;
	private JButton bSolicitar;

	public PMisTurnos(FTurnosEmpleado ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// CENTER: turnos arriba y solicitudes abajo
		JPanel pListas = new JPanel(new GridLayout(2, 1));
		this.modeloTurnos = new DefaultListModel<Turno>();
		this.liTurnos = new JList<Turno>(this.modeloTurnos);
		JScrollPane sTurnos = new JScrollPane(this.liTurnos);
		sTurnos.setBorder(BorderFactory.createTitledBorder("Mis turnos"));
		pListas.add(sTurnos);

		this.modeloSolicitudes = new DefaultListModel<SolicitudCambioTurno>();
		JScrollPane sSolicitudes = new JScrollPane(new JList<SolicitudCambioTurno>(this.modeloSolicitudes));
		sSolicitudes.setBorder(BorderFactory.createTitledBorder("Mis solicitudes de cambio"));
		pListas.add(sSolicitudes);
		this.add(pListas, BorderLayout.CENTER);

		// SOUTH: la acción
		JPanel pBotones = new JPanel();
		this.bSolicitar = new JButton("Solicitar cambio del turno seleccionado");
		this.bSolicitar.addActionListener(this);
		pBotones.add(this.bSolicitar);
		this.add(pBotones, BorderLayout.SOUTH);

		this.actualizar();
	}

	public void actualizar() {
		this.modeloTurnos.clear();
		for (Turno turno : this.ventana.getMisTurnos()) {
			this.modeloTurnos.addElement(turno);
		}
		this.modeloSolicitudes.clear();
		try {
			for (SolicitudCambioTurno solicitud : this.ventana.consultarMisSolicitudes()) {
				this.modeloSolicitudes.addElement(solicitud);
			}
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Turno turno = this.liTurnos.getSelectedValue();
		if (turno == null) {
			this.ventana.mostrarError(new Exception("Seleccione un turno de la lista"));
			return;
		}
		try {
			// Nuevo día y horario; por defecto, los del turno actual
			JComboBox<String> cDia = new JComboBox<String>();
			for (DayOfWeek dia : DayOfWeek.values()) {
				cDia.addItem(HorarioAtencion.nombreDia(dia));
			}
			cDia.setSelectedIndex(turno.getDia().ordinal());
			JTextField tInicio = new JTextField(turno.getHoraInicio().toString());
			JTextField tFin = new JTextField(turno.getHoraFin().toString());

			PFormulario formulario = new PFormulario();
			formulario.agregar("Nuevo día", cDia);
			formulario.agregar("Nueva hora de inicio (hh:mm)", tInicio);
			formulario.agregar("Nueva hora de fin (hh:mm)", tFin);
			if (formulario.mostrar(this.ventana, "Cambiar " + turno)) {
				SolicitudCambioTurno solicitud = this.ventana.solicitarCambio(turno,
						DayOfWeek.values()[cDia.getSelectedIndex()], PFormulario.leerHora(tInicio, "La hora de inicio"),
						PFormulario.leerHora(tFin, "La hora de fin"));
				this.ventana.mostrarMensaje(solicitud + ". Queda pendiente de aprobación del administrador");
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
