package presentacion.academias;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import modelo.academias.Disciplina;
import modelo.academias.Instalacion;
import modelo.academias.MesaTenisMesa;
import presentacion.ModeloTabla;

/**
 * Instalaciones del club, filtradas por disciplina, con las reglas que importan para reservar.
 */
@SuppressWarnings("serial")
public class PInstalaciones extends JPanel implements ActionListener {

	private static final String TODAS = "Todas";

	private FAcademias ventana;

	private JComboBox<Object> cDisciplina;
	private ModeloTabla modelo;

	public PInstalaciones(FAcademias ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: filtro de disciplina
		JPanel pFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		this.cDisciplina = new JComboBox<Object>();
		this.cDisciplina.addItem(TODAS);
		for (Disciplina disciplina : ventana.getDisciplinas()) {
			this.cDisciplina.addItem(disciplina);
		}
		this.cDisciplina.addActionListener(this);
		pFiltro.add(new JLabel("Disciplina"));
		pFiltro.add(this.cDisciplina);
		this.add(pFiltro, BorderLayout.NORTH);

		// CENTER: instalaciones
		this.modelo = new ModeloTabla(
				new String[] { "Id", "Nombre", "Disciplina", "Reservable", "Bebidas calientes", "Reservas" });
		JTable tabla = new JTable(this.modelo);
		ModeloTabla.ajustarAnchos(tabla, new int[] { 40, 180, 110, 80, 120, 70 });
		this.add(new JScrollPane(tabla), BorderLayout.CENTER);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		Object filtro = this.cDisciplina.getSelectedItem();
		Disciplina disciplina = filtro instanceof Disciplina ? (Disciplina) filtro : null;
		for (Instalacion instalacion : this.ventana.consultarInstalaciones(disciplina)) {
			String techada = "";
			if (instalacion instanceof MesaTenisMesa) {
				techada = ((MesaTenisMesa) instalacion).isTechada() ? " (techada)" : " (al aire libre)";
			}
			this.modelo.agregarFila(new Object[] { instalacion.getId(), instalacion.getNombre() + techada,
					instalacion.getDisciplina() == null ? "Deportes de conjunto" : instalacion.getDisciplina(),
					instalacion.esReservable() ? "sí" : "no",
					instalacion.restringeBebidaCaliente() ? "no permitidas" : "permitidas",
					instalacion.getReservas().size() });
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		this.actualizar();
	}
}
