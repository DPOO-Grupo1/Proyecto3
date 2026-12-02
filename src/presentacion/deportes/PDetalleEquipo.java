package presentacion.deportes;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import modelo.deportes.Equipo;
import modelo.deportes.JugadorEquipo;
import modelo.usuarios.Entrenador;

/**
 * Datos y jugadores activos del equipo seleccionado. También observa al gestor de deportes:
 * si cambia el equipo que está mostrando (por ejemplo, un jugador nuevo), se vuelve a pintar.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PDetalleEquipo extends JPanel implements Observer {

	private Equipo equipo;

	private JLabel lEquipo;
	private JLabel lEstado;
	private JLabel lEntrenador;
	private JLabel lCupo;
	private DefaultListModel<JugadorEquipo> modelo;
	private JList<JugadorEquipo> liJugadores;

	public PDetalleEquipo() {
		this.setLayout(new BorderLayout());
		this.setBorder(BorderFactory.createTitledBorder("Detalle del equipo"));

		// NORTH: datos del equipo, una fila por dato
		this.lEquipo = new JLabel();
		this.lEstado = new JLabel();
		this.lEntrenador = new JLabel();
		this.lCupo = new JLabel();
		JPanel pDatos = new JPanel(new GridLayout(4, 1));
		pDatos.add(this.crearFila("Equipo: ", this.lEquipo));
		pDatos.add(this.crearFila("Estado: ", this.lEstado));
		pDatos.add(this.crearFila("Entrenador: ", this.lEntrenador));
		pDatos.add(this.crearFila("Jugadores activos: ", this.lCupo));
		this.add(pDatos, BorderLayout.NORTH);

		// CENTER: jugadores activos
		this.modelo = new DefaultListModel<JugadorEquipo>();
		this.liJugadores = new JList<JugadorEquipo>(this.modelo);
		this.liJugadores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JScrollPane scroll = new JScrollPane(this.liJugadores);
		scroll.setBorder(BorderFactory.createTitledBorder("Jugadores activos"));
		this.add(scroll, BorderLayout.CENTER);
	}

	private JPanel crearFila(String titulo, JLabel dato) {
		JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT));
		fila.add(new JLabel(titulo));
		fila.add(dato);
		return fila;
	}

	public void mostrar(Equipo equipo) {
		this.equipo = equipo;
		this.modelo.clear();
		if (equipo == null) {
			this.lEquipo.setText("");
			this.lEstado.setText("");
			this.lEntrenador.setText("");
			this.lCupo.setText("");
			return;
		}
		Entrenador entrenador = equipo.getEntrenador();
		this.lEquipo.setText(equipo.toString());
		this.lEstado.setText(equipo.estaActivo() ? "activo" : "dado de baja");
		this.lEntrenador.setText(entrenador == null ? "sin asignar" : entrenador.getNombreCompleto());
		this.lCupo.setText(equipo.getJugadoresActivos().size() + " de " + equipo.getCupoMaximo());
		for (JugadorEquipo jugador : equipo.getJugadoresActivos()) {
			this.modelo.addElement(jugador);
		}
	}

	public JugadorEquipo getJugadorSeleccionado() {
		return this.liJugadores.getSelectedValue();
	}

	@Override
	public void update(Observable o, Object arg) {
		this.mostrar(this.equipo);
	}
}
