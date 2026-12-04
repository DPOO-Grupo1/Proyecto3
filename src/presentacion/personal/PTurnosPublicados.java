package presentacion.personal;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.personal.HorarioAtencion;
import modelo.personal.Turno;
import modelo.usuarios.Empleado;
import presentacion.PFormulario;

/**
 * Turnos publicados (RF33). Agregar un turno publica la semana actual más el nuevo;
 * publicar una semana nueva reemplaza todos los turnos. En los dos casos el gestor revisa
 * que no haya solapes y que el horario de atención quede cubierto.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PTurnosPublicados extends JPanel implements Observer, ActionListener {

	private FPersonal ventana;
	private DefaultListModel<Turno> modelo;
	private JButton bAgregar;
	private JButton bPublicar;

	public PTurnosPublicados(FPersonal ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		this.modelo = new DefaultListModel<Turno>();
		JScrollPane scroll = new JScrollPane(new JList<Turno>(this.modelo));
		scroll.setBorder(BorderFactory.createTitledBorder("Turnos de la semana"));
		this.add(scroll, BorderLayout.CENTER);

		JPanel pBotones = new JPanel();
		this.bAgregar = new JButton("Agregar un turno");
		this.bPublicar = new JButton("Publicar semana nueva (reemplaza)");
		this.bAgregar.addActionListener(this);
		this.bPublicar.addActionListener(this);
		pBotones.add(this.bAgregar);
		pBotones.add(this.bPublicar);
		this.add(pBotones, BorderLayout.SOUTH);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.clear();
		for (Turno turno : this.ventana.getTurnos()) {
			this.modelo.addElement(turno);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			if (e.getSource() == this.bAgregar) {
				this.agregar();
			} else if (e.getSource() == this.bPublicar) {
				this.publicarSemana();
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	// Copia de los turnos publicados más el nuevo
	private void agregar() throws ClubException {
		Turno turno = this.leerTurno(this.ventana.siguienteIdTurno());
		if (turno == null) {
			return;
		}
		List<Turno> semana = new ArrayList<Turno>(this.ventana.getTurnos());
		semana.add(turno);
		this.ventana.publicarTurnos(semana);
		this.ventana.mostrarMensaje("Se agregó " + turno);
	}

	// Se arma la semana completa y se publica de una vez, porque la cobertura se revisa sobre todos los turnos
	private void publicarSemana() throws ClubException {
		List<Turno> semana = new ArrayList<Turno>();
		boolean otro = true;
		while (otro) {
			Turno turno = this.leerTurno(semana.size() + 1);
			if (turno == null) {
				return; // cancelaron: no se publica nada
			}
			semana.add(turno);
			int respuesta = JOptionPane.showConfirmDialog(this.ventana,
					semana.size() + " turno(s) en la semana. ¿Agregar otro?", "Publicar semana",
					JOptionPane.YES_NO_OPTION);
			otro = respuesta == JOptionPane.YES_OPTION;
		}
		this.ventana.publicarTurnos(semana);
		this.ventana.mostrarMensaje("Se publicaron " + semana.size() + " turnos");
	}

	// Formulario de un turno: empleado, día y horario. Devuelve null si cancelan
	private Turno leerTurno(int id) throws ClubException {
		JComboBox<Empleado> cEmpleado = new JComboBox<Empleado>();
		for (Empleado empleado : this.ventana.getEmpleados()) {
			cEmpleado.addItem(empleado);
		}
		JComboBox<String> cDia = new JComboBox<String>();
		for (DayOfWeek dia : DayOfWeek.values()) {
			cDia.addItem(HorarioAtencion.nombreDia(dia));
		}
		JTextField tInicio = new JTextField("06:00");
		JTextField tFin = new JTextField("20:00");

		PFormulario formulario = new PFormulario();
		formulario.agregar("Empleado", cEmpleado);
		formulario.agregar("Día", cDia);
		formulario.agregar("Hora de inicio (hh:mm)", tInicio);
		formulario.agregar("Hora de fin (hh:mm)", tFin);
		if (!formulario.mostrar(this.ventana, "Turno #" + id)) {
			return null;
		}
		return new Turno(id, (Empleado) cEmpleado.getSelectedItem(), DayOfWeek.values()[cDia.getSelectedIndex()],
				PFormulario.leerHora(tInicio, "La hora de inicio"), PFormulario.leerHora(tFin, "La hora de fin"));
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
