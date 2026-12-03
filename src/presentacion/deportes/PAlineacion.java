package presentacion.deportes;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Partido;
import presentacion.PFormulario;

/**
 * Formulario para definir la alineación de un equipo en un partido (HU-T05).
 * Solo muestra los jugadores que pueden jugar: activos, sin suspensión y, si el partido es oficial,
 * de la nómina. Aparecen marcados los que ya estaban alineados (o todos, si no había alineación).
 * El gestor de todas formas vuelve a revisar cada regla.
 */
@SuppressWarnings("serial")
public class PAlineacion extends PFormulario implements ActionListener {

	private Partido partido;
	private JComboBox<Equipo> cEquipo;
	private DefaultListModel<JugadorEquipo> modelo;
	private JList<JugadorEquipo> liJugadores;

	public PAlineacion(Partido partido, List<Equipo> equipos) {
		this.partido = partido;
		this.cEquipo = new JComboBox<Equipo>();
		for (Equipo equipo : equipos) {
			this.cEquipo.addItem(equipo);
		}
		this.cEquipo.addActionListener(this);
		this.modelo = new DefaultListModel<JugadorEquipo>();
		this.liJugadores = new JList<JugadorEquipo>(this.modelo);
		this.liJugadores.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		this.liJugadores.setVisibleRowCount(10);

		this.agregar("Equipo", this.cEquipo);
		this.agregar("Jugadores (Cmd o Ctrl para varios)", new JScrollPane(this.liJugadores));
		this.cargarJugadores();
	}

	private void cargarJugadores() {
		this.modelo.clear();
		Equipo equipo = this.getEquipo();
		if (equipo == null) {
			return;
		}
		List<JugadorEquipo> yaAlineados = this.partido.getAlineacion(equipo);
		List<Integer> marcados = new ArrayList<Integer>();
		for (JugadorEquipo jugador : equipo.getJugadoresActivos()) {
			if (jugador.estaHabilitadoPara(this.partido) && this.partido.estaEnNomina(jugador)) {
				if (yaAlineados.isEmpty() || yaAlineados.contains(jugador)) {
					marcados.add(this.modelo.size());
				}
				this.modelo.addElement(jugador);
			}
		}
		int[] indices = new int[marcados.size()];
		for (int i = 0; i < indices.length; i++) {
			indices[i] = marcados.get(i);
		}
		this.liJugadores.setSelectedIndices(indices);
	}

	public Equipo getEquipo() {
		return (Equipo) this.cEquipo.getSelectedItem();
	}

	public List<JugadorEquipo> getJugadores() {
		return this.liJugadores.getSelectedValuesList();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		// Cambió el equipo
		this.cargarJugadores();
	}
}
