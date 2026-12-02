package presentacion.torneos;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import excepciones.ClubException;
import excepciones.DatoInvalidoException;
import modelo.deportes.Equipo;
import modelo.torneos.BonoDescuento;
import modelo.torneos.InscripcionEquipo;
import modelo.torneos.InscripcionIndividual;
import modelo.torneos.InscripcionTorneo;
import modelo.torneos.Torneo;
import modelo.torneos.TorneoConjunto;
import modelo.torneos.TorneoIndividual;
import modelo.usuarios.Usuario;

/**
 * Acciones de quien juega sobre el torneo seleccionado. Si el usuario es entrenador,
 * aparecen también los botones para inscribir y retirar sus equipos.
 */
@SuppressWarnings("serial")
public class PBotonesTorneosJugador extends JPanel implements ActionListener {

	private FTorneosJugador ventana;

	private JButton bInscribirme;
	private JButton bSalirme;
	private JButton bBonos;
	private JButton bInscribirEquipo;
	private JButton bRetirarEquipo;

	public PBotonesTorneosJugador(FTorneosJugador ventana, boolean esEntrenador) {
		this.ventana = ventana;
		this.setLayout(new GridLayout(esEntrenador ? 2 : 1, 3, 5, 5));
		this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

		this.bInscribirme = this.crearBoton("Inscribirme en el torneo seleccionado");
		this.bSalirme = this.crearBoton("Salirme del torneo seleccionado");
		this.bBonos = this.crearBoton("Ver mis bonos de descuento");
		if (esEntrenador) {
			this.bInscribirEquipo = this.crearBoton("Inscribir uno de mis equipos");
			this.bRetirarEquipo = this.crearBoton("Retirar uno de mis equipos");
		}
	}

	private JButton crearBoton(String texto) {
		JButton boton = new JButton(texto);
		boton.addActionListener(this);
		this.add(boton);
		return boton;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			if (e.getSource() == this.bBonos) {
				this.verBonos();
				return;
			}
			Torneo torneo = this.ventana.getTorneoSeleccionado();
			if (torneo == null) {
				throw new DatoInvalidoException("Seleccione un torneo de la lista");
			}
			if (e.getSource() == this.bInscribirme) {
				this.inscribirme(torneo);
			} else if (e.getSource() == this.bSalirme) {
				this.salirme(torneo);
			} else if (e.getSource() == this.bInscribirEquipo) {
				this.inscribirEquipo(torneo);
			} else if (e.getSource() == this.bRetirarEquipo) {
				this.retirarEquipo(torneo);
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	// HU-TI03
	private void inscribirme(Torneo torneo) throws ClubException {
		if (!(torneo instanceof TorneoIndividual)) {
			throw new DatoInvalidoException("En " + torneo.getNombre() + " se inscriben equipos, no jugadores");
		}
		Usuario pareja = null;
		if (((TorneoIndividual) torneo).esDobles()) {
			String login = JOptionPane.showInputDialog(this.ventana, "Login de su pareja");
			if (login == null) {
				return;
			}
			pareja = this.ventana.buscarUsuario(login.trim());
		}
		InscripcionIndividual inscripcion = this.ventana.inscribirme(torneo, pareja);
		this.ventana.mostrarMensaje("Quedó inscrito en " + torneo.getNombre() + " con un cupo "
				+ (inscripcion.isPreferencial() ? "preferencial" : "regular") + ". Valor a pagar: $"
				+ (long) inscripcion.getValorPagado());
	}

	// HU-TI05
	private void salirme(Torneo torneo) throws ClubException {
		InscripcionTorneo inscripcion = torneo.buscarInscripcionDe(this.ventana.getUsuario());
		if (inscripcion == null) {
			throw new DatoInvalidoException("No está inscrito en " + torneo.getNombre());
		}
		int respuesta = JOptionPane.showConfirmDialog(this.ventana,
				"Se va a retirar la inscripción de " + inscripcion.getNombre() + ". ¿Continuar?", "Salirme del torneo",
				JOptionPane.YES_NO_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			this.ventana.retirar(torneo, inscripcion);
		}
	}

	// HU-TI10
	private void verBonos() {
		List<BonoDescuento> bonos = this.ventana.consultarBonos();
		String texto = bonos.isEmpty() ? "No tiene bonos de descuento." : "";
		for (BonoDescuento bono : bonos) {
			texto += bono + "\n";
		}
		JOptionPane.showMessageDialog(this.ventana, texto, "Mis bonos", JOptionPane.INFORMATION_MESSAGE);
	}

	// HU-TI04
	private void inscribirEquipo(Torneo torneo) throws ClubException {
		if (!(torneo instanceof TorneoConjunto)) {
			throw new DatoInvalidoException("En " + torneo.getNombre() + " se inscriben jugadores, no equipos");
		}
		List<Equipo> equipos = this.ventana.getMisEquiposPara((TorneoConjunto) torneo);
		if (equipos.isEmpty()) {
			throw new DatoInvalidoException("No entrena equipos activos de " + torneo.getDescripcion());
		}
		Object elegido = JOptionPane.showInputDialog(this.ventana, "Equipo", "Inscribir en " + torneo.getNombre(),
				JOptionPane.QUESTION_MESSAGE, null, equipos.toArray(), equipos.get(0));
		if (elegido == null) {
			return;
		}
		InscripcionEquipo inscripcion = this.ventana.inscribirEquipo(torneo, (Equipo) elegido);
		this.ventana.mostrarMensaje(inscripcion.getNombre() + " quedó inscrito con un cupo "
				+ (inscripcion.isPreferencial() ? "preferencial" : "regular") + ". Valor a pagar: $"
				+ (long) inscripcion.getValorPagado());
	}

	// HU-TI05
	private void retirarEquipo(Torneo torneo) throws ClubException {
		List<InscripcionTorneo> mias = this.ventana.getInscripcionesDeMisEquipos(torneo);
		if (mias.isEmpty()) {
			throw new DatoInvalidoException("Ninguno de sus equipos está inscrito en " + torneo.getNombre());
		}
		Object elegido = JOptionPane.showInputDialog(this.ventana, "Inscripción a retirar", "Retirar equipo",
				JOptionPane.QUESTION_MESSAGE, null, mias.toArray(), mias.get(0));
		if (elegido != null) {
			this.ventana.retirar(torneo, (InscripcionTorneo) elegido);
		}
	}
}
