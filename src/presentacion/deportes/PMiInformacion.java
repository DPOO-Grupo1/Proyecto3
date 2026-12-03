package presentacion.deportes;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Map;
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
 * Información deportiva del socio (HU-S10): los equipos donde juega y, del seleccionado, sus partidos,
 * el resumen de resultados y las estadísticas acumuladas del socio.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMiInformacion extends JPanel implements Observer, ListSelectionListener {

	private FDeportesSocio ventana;

	private DefaultListModel<JugadorEquipo> mEquipos;
	private JList<JugadorEquipo> liEquipos;
	private DefaultListModel<String> mPartidos;
	private DefaultListModel<String> mResumen;

	public PMiInformacion(FDeportesSocio ventana) {
		this.ventana = ventana;
		this.setLayout(new GridLayout(3, 1, 0, 5));
		this.setBorder(BorderFactory.createTitledBorder("Mi información deportiva"));
		this.setPreferredSize(new Dimension(340, 480));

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

		this.mResumen = new DefaultListModel<String>();
		JScrollPane sResumen = new JScrollPane(new JList<String>(this.mResumen));
		sResumen.setBorder(BorderFactory.createTitledBorder("Resultados del equipo y mis estadísticas"));
		this.add(sResumen);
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
		this.mResumen.clear();
		JugadorEquipo participacion = this.liEquipos.getSelectedValue();
		if (participacion == null) {
			this.mPartidos.addElement("(no pertenece a ningún equipo)");
			return;
		}
		this.mostrarResumen(participacion);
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

	private void mostrarResumen(JugadorEquipo participacion) {
		try {
			Map<String, Integer> resumen = this.ventana.consultarResumenEquipo(participacion);
			if (resumen.get("Partidos jugados") == 0) {
				this.mResumen.addElement("El equipo no tiene partidos jugados (todo en 0)");
			}
			for (String dato : resumen.keySet()) {
				this.mResumen.addElement(dato + ": " + resumen.get(dato));
			}
			Map<String, Integer> mias = this.ventana.consultarMisEstadisticas(participacion);
			String texto = "Mis estadísticas:";
			for (String dato : mias.keySet()) {
				texto += " " + dato + " " + mias.get(dato) + ".";
			}
			this.mResumen.addElement(texto);
		} catch (PermisoDenegadoException e) {
			this.mResumen.addElement(e.getMessage());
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
