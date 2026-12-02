package presentacion.deportes;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import excepciones.ClubException;
import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.usuarios.Entrenador;

/**
 * Acciones sobre el equipo y el jugador seleccionados: asignar entrenador,
 * retirar jugador (HU-A05) y dar de baja el equipo (HU-A06).
 */
@SuppressWarnings("serial")
public class PBotonesEquipo extends JPanel implements ActionListener {

	private FEquiposAdministrador ventana;

	private JButton bEntrenador;
	private JButton bRetirar;
	private JButton bBaja;

	public PBotonesEquipo(FEquiposAdministrador ventana) {
		this.ventana = ventana;

		// JPanel usa FlowLayout: los botones quedan uno al lado del otro
		this.bEntrenador = new JButton("Asignar entrenador");
		this.bRetirar = new JButton("Retirar jugador seleccionado");
		this.bBaja = new JButton("Dar de baja el equipo");
		this.bEntrenador.addActionListener(this);
		this.bRetirar.addActionListener(this);
		this.bBaja.addActionListener(this);
		this.add(this.bEntrenador);
		this.add(this.bRetirar);
		this.add(this.bBaja);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Equipo equipo = this.ventana.getEquipoSeleccionado();
		if (equipo == null) {
			this.ventana.mostrarError(new Exception("Seleccione un equipo de la lista"));
			return;
		}
		try {
			if (e.getSource() == this.bEntrenador) {
				this.asignarEntrenador(equipo);
			} else if (e.getSource() == this.bRetirar) {
				this.retirarJugador();
			} else if (e.getSource() == this.bBaja) {
				this.darDeBaja(equipo);
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	private void asignarEntrenador(Equipo equipo) throws ClubException {
		List<Entrenador> entrenadores = this.ventana.getEntrenadores();
		// Diálogo con una lista desplegable; retorna null si cancelan
		Object elegido = JOptionPane.showInputDialog(this.ventana, "Entrenador de " + equipo.getNombre(),
				"Asignar entrenador", JOptionPane.QUESTION_MESSAGE, null, entrenadores.toArray(),
				equipo.getEntrenador());
		if (elegido != null) {
			this.ventana.asignarEntrenador(equipo, (Entrenador) elegido);
		}
	}

	private void retirarJugador() throws ClubException {
		JugadorEquipo jugador = this.ventana.getJugadorSeleccionado();
		if (jugador == null) {
			this.ventana.mostrarError(new Exception("Seleccione un jugador en el detalle del equipo"));
			return;
		}
		int respuesta = JOptionPane.showConfirmDialog(this.ventana, "¿Retirar a " + jugador + "?",
				"Retirar jugador", JOptionPane.YES_NO_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			this.ventana.retirarJugador(jugador);
		}
	}

	private void darDeBaja(Equipo equipo) throws ClubException {
		int respuesta = JOptionPane.showConfirmDialog(this.ventana,
				"Sus jugadores quedarán inactivos. ¿Dar de baja " + equipo.getNombre() + "?", "Dar de baja",
				JOptionPane.YES_NO_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			this.ventana.darDeBaja(equipo);
		}
	}
}
