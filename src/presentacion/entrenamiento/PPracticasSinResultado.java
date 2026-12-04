package presentacion.entrenamiento;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import excepciones.ClubException;
import modelo.academias.Disciplina;
import modelo.academias.EstadisticaPractica;
import modelo.academias.EstadisticaTenisMesa;
import modelo.academias.EstadisticaTenisPadel;
import modelo.academias.Modalidad;
import modelo.academias.PartidoPractica;
import modelo.usuarios.Socio;
import presentacion.ModeloTabla;
import presentacion.PFormulario;

/**
 * HU-T10: partidos de práctica programados que todavía no tienen resultado. El entrenador escoge uno
 * y registra los sets y las estadísticas de cada jugador; el gestor calcula el ganador y el nuevo ELO.
 * Observa al gestor de academias: un partido nuevo aparece aquí y uno registrado desaparece.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PPracticasSinResultado extends JPanel implements Observer, ActionListener {

	private FEntrenamientos ventana;

	private List<PartidoPractica> partidos;
	private ModeloTabla modelo;
	private JTable tabla;
	private JButton bRegistrar;

	public PPracticasSinResultado(FEntrenamientos ventana) {
		this.ventana = ventana;
		this.partidos = new ArrayList<PartidoPractica>();
		this.setLayout(new BorderLayout());

		this.modelo = new ModeloTabla(new String[] { "Partido", "Fecha", "Horario", "Disciplina", "Modalidad", "Participantes" });
		this.tabla = new JTable(this.modelo);
		this.tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		ModeloTabla.ajustarAnchos(this.tabla, new int[] { 60, 90, 100, 100, 90, 340 });
		this.add(new JScrollPane(this.tabla), BorderLayout.CENTER);

		JPanel pBotones = new JPanel();
		this.bRegistrar = new JButton("Registrar resultado del partido seleccionado");
		this.bRegistrar.addActionListener(this);
		pBotones.add(this.bRegistrar);
		this.add(pBotones, BorderLayout.SOUTH);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		this.partidos.clear();
		try {
			this.partidos.addAll(this.ventana.consultarPartidosSinResultado());
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
		for (PartidoPractica partido : this.partidos) {
			String participantes = "";
			for (Socio socio : partido.getParticipantes()) {
				participantes += (participantes.isEmpty() ? "" : ", ") + socio.getNombreCompleto();
			}
			this.modelo.agregarFila(new Object[] { partido.getId(), partido.getReserva().getFecha(),
					partido.getReserva().getHoraInicio() + " - " + partido.getReserva().getHoraFin(),
					partido.getReserva().getInstalacion().getDisciplina(), partido.getReserva().getModalidad(),
					participantes });
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() != this.bRegistrar) {
			return;
		}
		int fila = this.tabla.getSelectedRow();
		if (fila < 0) {
			this.ventana.mostrarError(new Exception("Seleccione un partido de la tabla"));
			return;
		}
		try {
			this.registrarResultado(this.partidos.get(fila));
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	/**
	 * Una fila por jugador. Tenis y pádel piden sets, games, aces y errores no forzados;
	 * tenis de mesa pide sets y puntos.
	 */
	private void registrarResultado(PartidoPractica partido) throws ClubException {
		Disciplina disciplina = partido.getReserva().getInstalacion().getDisciplina();
		boolean esMesa = disciplina != null && disciplina.getNombre().equalsIgnoreCase("Tenis de mesa");
		String[] columnas = esMesa ? new String[] { "Jugador", "Sets", "Puntos" }
				: new String[] { "Jugador", "Sets", "Games", "Aces", "Errores no forzados" };

		JPanel pDatos = new JPanel(new GridLayout(0, columnas.length, 5, 5));
		for (String columna : columnas) {
			pDatos.add(new JLabel(columna));
		}
		List<Socio> jugadores = partido.getParticipantes();
		List<JTextField[]> campos = new ArrayList<JTextField[]>();
		for (int i = 0; i < jugadores.size(); i++) {
			String nombre = jugadores.get(i).getNombreCompleto();
			if (partido.getReserva().getModalidad() == Modalidad.DOBLES) {
				nombre += i < 2 ? " (pareja 1)" : " (pareja 2)";
			}
			pDatos.add(new JLabel(nombre));
			JTextField[] fila = new JTextField[columnas.length - 1];
			for (int c = 0; c < fila.length; c++) {
				fila[c] = new JTextField("0", 4);
				pDatos.add(fila[c]);
			}
			campos.add(fila);
		}

		int respuesta = JOptionPane.showConfirmDialog(this.ventana, pDatos, "Resultado del partido " + partido.getId(),
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (respuesta != JOptionPane.OK_OPTION) {
			return;
		}

		Map<Socio, EstadisticaPractica> estadisticas = new HashMap<Socio, EstadisticaPractica>();
		for (int i = 0; i < jugadores.size(); i++) {
			JTextField[] fila = campos.get(i);
			int sets = PFormulario.leerEntero(fila[0], "Los sets");
			if (esMesa) {
				estadisticas.put(jugadores.get(i), new EstadisticaTenisMesa(sets, PFormulario.leerEntero(fila[1], "Los puntos")));
			} else {
				estadisticas.put(jugadores.get(i), new EstadisticaTenisPadel(sets, PFormulario.leerEntero(fila[1], "Los games"),
						PFormulario.leerEntero(fila[2], "Los aces"), PFormulario.leerEntero(fila[3], "Los errores")));
			}
		}
		this.ventana.registrarResultadoPractica(partido, estadisticas);
		this.ventana.mostrarMensaje("Resultado registrado. Ganó " + partido.getGanador().getNombreCompleto()
				+ " y se actualizó el ELO de los jugadores");
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
