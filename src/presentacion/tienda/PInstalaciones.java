package presentacion.tienda;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import modelo.academias.Instalacion;
import presentacion.ModeloTabla;

/**
 * Instalaciones del club con su disciplina y su estado (HU-A07).
 * Son de solo lectura: las instalaciones no cambian desde esta ventana.
 */
@SuppressWarnings("serial")
public class PInstalaciones extends JPanel {

	public PInstalaciones(FInventario ventana) {
		this.setLayout(new BorderLayout());

		ModeloTabla modelo = new ModeloTabla(new String[] { "Id", "Nombre", "Disciplina", "Estado" });
		for (Instalacion instalacion : ventana.getInstalaciones()) {
			String disciplina = "Deportes de conjunto";
			if (instalacion.getDisciplina() != null) {
				disciplina = instalacion.getDisciplina().getNombre();
			}
			String estado = "Solo entrenamientos";
			if (instalacion.esReservable()) {
				estado = "Reservable";
			}
			modelo.agregarFila(new Object[] { instalacion.getId(), instalacion.getNombre(), disciplina, estado });
		}
		this.add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
	}
}
