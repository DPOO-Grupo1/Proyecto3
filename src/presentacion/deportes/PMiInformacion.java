package presentacion.deportes;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import excepciones.PermisoDenegadoException;
import modelo.deportes.JugadorEquipo;
import modelo.partidos.Partido;

/**
 * Información deportiva del socio: los equipos donde juega y los partidos del equipo seleccionado.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMiInformacion extends JPanel implements Observer, ListSelectionListener {

	private FDeportesSocio ventana;

	private DefaultListModel<JugadorEquipo> mEquipos;
	private JList<JugadorEquipo> liEquipos;
	private DefaultListModel<String> mPartidos;

	public PMiInformacion(FDeportesSocio ventana) {
		this.ventana = ventana;
		this.setLayout(new GridLayout(2, 1, 0, 5));
		this.setBorder(BorderFactory.createTitledBorder("Mi información deportiva"));
		this.setPreferredSize(new Dimension(320, 400));

		this.mEquipos = new DefaultListModel<JugadorEquipo>();
		this.liEquipos = new JList<JugadorEquipo>(this.mEquipos);
		this.liEquipos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		this.liEquipos.addListSelectionListener(this);
		JScrollPane sEquipos = new JScrollPane(this.liEquipos);
		sEquipos.setBorder(BorderFactory.createTitledBorder("Mis equipos"));
		this.add(sEquipos);

		this.mPartidos = new DefaultListModel<String>();
		JScrollPane sPartidos = new JScrollPane(new JList<String>(this.mPartidos));
		sPartidos.setBorder(BorderFactory.createTitledBorder("Partidos del equipo seleccionado"));
		this.add(sPartidos);
	}

	public void actualizar() {
		JugadorEquipo seleccionado = this.liEquipos.getSelectedValue();
		this.mEquipos.clear();
		try {
			for (JugadorEquipo participacion : this.ventana.consultarInformacion()) {
				this.mEquipos.addElement(participacion);
			}
		} catch (PermisoDenegadoException e) {
			this.mPartidos.clear();
			this.mPartidos.addElement(e.getMessage());
			return;
		}
		if (seleccionado != null && this.mEquipos.contains(seleccionado)) {
			this.liEquipos.setSelectedValue(seleccionado, true);
		} else if (!this.mEquipos.isEmpty()) {
			this.liEquipos.setSelectedIndex(0);
		}
		this.mostrarPartidos();
	}

	private void mostrarPartidos() {
		this.mPartidos.clear();
		JugadorEquipo participacion = this.liEquipos.getSelectedValue();
		if (participacion == null) {
			this.mPartidos.addElement("(no pertenece a ningún equipo)");
			return;
		}
		try {
			for (Partido partido : this.ventana.consultarPartidosDe(participacion)) {
				this.mPartidos.addElement(partido.toString());
			}
		} catch (PermisoDenegadoException e) {
			this.mPartidos.addElement(e.getMessage());
			return;
		}
		if (this.mPartidos.isEmpty()) {
			this.mPartidos.addElement("(el equipo no tiene partidos)");
		}
	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		if (!e.getValueIsAdjusting()) {
			this.mostrarPartidos();
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
