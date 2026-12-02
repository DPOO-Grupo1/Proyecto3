package presentacion.torneos;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import modelo.torneos.EncuentroTorneo;
import modelo.torneos.FilaTorneo;
import modelo.torneos.InscripcionTorneo;
import modelo.torneos.Torneo;
import presentacion.ModeloTabla;

/**
 * Historial del torneo seleccionado (HU-TI09): cupos, premio, inscripciones, encuentros y posiciones.
 * Observa al gestor de torneos: al registrar un resultado, los encuentros y las posiciones se actualizan solos.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PDetalleTorneo extends JPanel implements Observer {

	private FTorneos ventana;
	private Torneo torneo;

	private JLabel lDescripcion;
	private JLabel lCupos;
	private JLabel lPremio;
	private DefaultListModel<InscripcionTorneo> mInscripciones;
	private JList<InscripcionTorneo> liInscripciones;
	private DefaultListModel<EncuentroTorneo> mEncuentros;
	private JList<EncuentroTorneo> liEncuentros;
	private ModeloTabla mPosiciones;

	public PDetalleTorneo(FTorneos ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout(0, 5));
		this.setBorder(BorderFactory.createTitledBorder("Detalle del torneo"));

		// NORTH: datos generales, una línea por dato
		this.lDescripcion = new JLabel(" ");
		this.lCupos = new JLabel(" ");
		this.lPremio = new JLabel(" ");
		JPanel pDatos = new JPanel(new GridLayout(3, 1));
		pDatos.add(this.lDescripcion);
		pDatos.add(this.lCupos);
		pDatos.add(this.lPremio);
		this.add(pDatos, BorderLayout.NORTH);

		// CENTER: inscripciones y encuentros, lado a lado (se seleccionan para retirar o registrar)
		this.mInscripciones = new DefaultListModel<InscripcionTorneo>();
		this.liInscripciones = new JList<InscripcionTorneo>(this.mInscripciones);
		this.liInscripciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		this.mEncuentros = new DefaultListModel<EncuentroTorneo>();
		this.liEncuentros = new JList<EncuentroTorneo>(this.mEncuentros);
		this.liEncuentros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JPanel pListas = new JPanel(new GridLayout(1, 2, 5, 0));
		pListas.add(this.crearSeccion("Inscripciones", this.liInscripciones));
		pListas.add(this.crearSeccion("Encuentros", this.liEncuentros));
		this.add(pListas, BorderLayout.CENTER);

		// SOUTH: posiciones
		String[] columnas = { "#", "Participante", "PJ", "PG", "PE", "PP", "A favor", "En contra", "Pts", "Etapa" };
		this.mPosiciones = new ModeloTabla(columnas);
		JTable tPosiciones = new JTable(this.mPosiciones);
		int[] anchos = { 25, 170, 35, 35, 35, 35, 55, 65, 35, 150 };
		ModeloTabla.ajustarAnchos(tPosiciones, anchos);
		JScrollPane sPosiciones = new JScrollPane(tPosiciones);
		sPosiciones.setBorder(BorderFactory.createTitledBorder("Posiciones"));
		sPosiciones.setPreferredSize(new Dimension(720, 170));
		this.add(sPosiciones, BorderLayout.SOUTH);
	}

	private JScrollPane crearSeccion(String titulo, JList<?> lista) {
		JScrollPane scroll = new JScrollPane(lista);
		scroll.setBorder(BorderFactory.createTitledBorder(titulo));
		scroll.setPreferredSize(new Dimension(360, 200));
		return scroll;
	}

	public void mostrar(Torneo torneo) {
		this.torneo = torneo;
		this.mInscripciones.clear();
		this.mEncuentros.clear();
		this.mPosiciones.limpiar();
		if (torneo == null) {
			this.lDescripcion.setText(" ");
			this.lCupos.setText(" ");
			this.lPremio.setText(" ");
			return;
		}
		this.lDescripcion.setText(torneo.getNombre() + ": " + torneo.getDescripcion() + ", " + torneo.getTipo()
				+ ", " + torneo.getFormato() + ". Día " + torneo.getFecha() + ". " + torneo.getEstado());
		this.lCupos.setText("Cupos: " + torneo.getCupos() + " (" + torneo.getCuposReservados()
				+ " preferenciales). Libres: " + torneo.getCuposRegularesLibres() + " regulares y "
				+ torneo.getCuposPreferencialesLibres() + " preferenciales"
				+ (torneo.isPreferencialesLiberados() ? " (ya se liberaron)" : ""));
		this.lPremio.setText("Premio: " + torneo.getTipo().describirPremio(torneo));

		for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
			this.mInscripciones.addElement(inscripcion);
		}
		for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
			this.mEncuentros.addElement(encuentro);
		}
		int posicion = 1;
		for (FilaTorneo fila : this.ventana.consultarPosiciones(torneo)) {
			Object[] datos = { posicion, fila.getParticipante().getNombre(), fila.getJugados(), fila.getGanados(),
					fila.getEmpatados(), fila.getPerdidos(), fila.getAFavor(), fila.getEnContra(), fila.getPuntos(),
					fila.getEtapa() };
			this.mPosiciones.agregarFila(datos);
			posicion++;
		}
	}

	public InscripcionTorneo getInscripcionSeleccionada() {
		return this.liInscripciones.getSelectedValue();
	}

	public EncuentroTorneo getEncuentroSeleccionado() {
		return this.liEncuentros.getSelectedValue();
	}

	@Override
	public void update(Observable o, Object arg) {
		this.mostrar(this.torneo);
	}
}
