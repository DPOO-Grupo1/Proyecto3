package presentacion.personal;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import excepciones.ClubException;
import modelo.personal.SolicitudCambioTurno;

/**
 * Solicitudes de cambio de turno (RF33): el administrador aprueba o rechaza la seleccionada.
 * Al aprobar, el gestor revisa que el cambio no deje sin cobertura el horario de atención.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PSolicitudes extends JPanel implements Observer, ActionListener {

	private FPersonal ventana;
	private DefaultListModel<SolicitudCambioTurno> modelo;
	private JList<SolicitudCambioTurno> liSolicitudes;
	private JButton bAprobar;
	private JButton bRechazar;

	public PSolicitudes(FPersonal ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		this.modelo = new DefaultListModel<SolicitudCambioTurno>();
		this.liSolicitudes = new JList<SolicitudCambioTurno>(this.modelo);
		JScrollPane scroll = new JScrollPane(this.liSolicitudes);
		scroll.setBorder(BorderFactory.createTitledBorder("Solicitudes de cambio de turno"));
		this.add(scroll, BorderLayout.CENTER);

		JPanel pBotones = new JPanel();
		this.bAprobar = new JButton("Aprobar");
		this.bRechazar = new JButton("Rechazar");
		this.bAprobar.addActionListener(this);
		this.bRechazar.addActionListener(this);
		pBotones.add(this.bAprobar);
		pBotones.add(this.bRechazar);
		this.add(pBotones, BorderLayout.SOUTH);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.clear();
		for (SolicitudCambioTurno solicitud : this.ventana.getSolicitudes()) {
			this.modelo.addElement(solicitud);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		SolicitudCambioTurno solicitud = this.liSolicitudes.getSelectedValue();
		if (solicitud == null) {
			this.ventana.mostrarError(new Exception("Seleccione una solicitud de la lista"));
			return;
		}
		try {
			boolean aprobar = e.getSource() == this.bAprobar;
			this.ventana.resolverSolicitud(solicitud, aprobar);
			this.ventana.mostrarMensaje(solicitud.toString());
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
