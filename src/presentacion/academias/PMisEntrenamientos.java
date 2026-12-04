package presentacion.academias;

import java.awt.BorderLayout;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import excepciones.ClubException;
import modelo.entrenamiento.Convocatoria;
import modelo.entrenamiento.SesionEntrenamiento;
import presentacion.ModeloTabla;

/**
 * Convocatorias de entrenamiento del socio (HU-S08) con su asistencia y evaluación (HU-S09).
 * Observa al gestor de entrenamiento: cuando el entrenador registra algo, se ve aquí.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMisEntrenamientos extends JPanel implements Observer {

	private FAcademiasSocio ventana;
	private ModeloTabla modelo;
	private JLabel lMensaje;

	public PMisEntrenamientos(FAcademiasSocio ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: aviso cuando no hay convocatorias (HU-S08 y HU-S09)
		this.lMensaje = new JLabel(" ");
		this.add(this.lMensaje, BorderLayout.NORTH);

		// CENTER: convocatorias (HU-S08) con su asistencia y evaluación (HU-S09)
		this.modelo = new ModeloTabla(new String[] { "Sesión", "Fecha", "Hora", "Duración", "Instalación", "Tipo",
				"Entrenador", "Asistencia", "Nota", "Comentario" });
		JTable tabla = new JTable(this.modelo);
		ModeloTabla.ajustarAnchos(tabla, new int[] { 45, 95, 105, 60, 140, 60, 100, 75, 35, 140 });
		this.add(new JScrollPane(tabla), BorderLayout.CENTER);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		try {
			for (Convocatoria convocatoria : this.ventana.consultarConvocatorias()) {
				SesionEntrenamiento sesion = convocatoria.getSesion();
				String tipo = "General";
				if (sesion.esDeEquipo()) {
					tipo = sesion.getEquipo().getNombre();
				} else if (sesion.getDisciplina() != null) {
					tipo = sesion.getDisciplina().getNombre();
				}
				boolean evaluada = convocatoria.tieneEvaluacion();
				this.modelo.agregarFila(new Object[] { sesion.getId(), sesion.getFecha(),
						sesion.getHora() + " - " + sesion.getHoraFin(), sesion.getDuracionMin() + " min",
						sesion.getInstalacion().getNombre(), tipo, sesion.getEntrenador().getNombreCompleto(),
						convocatoria.getAsistencia(), evaluada ? convocatoria.getEvaluacion().getNota() : "",
						evaluada ? convocatoria.getEvaluacion().getComentario() : "" });
			}
			if (this.modelo.getRowCount() == 0) {
				this.lMensaje.setText("  No tiene convocatorias a entrenamientos ni asistencias registradas.");
			} else {
				this.lMensaje.setText("  Las sesiones que todavía no tienen asistencia aparecen como pendiente.");
			}
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
