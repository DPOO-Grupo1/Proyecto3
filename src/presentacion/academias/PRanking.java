package presentacion.academias;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import excepciones.ClubException;
import modelo.academias.Disciplina;
import modelo.academias.Inscripcion;
import presentacion.ModeloTabla;

/**
 * Ranking de una disciplina, de mayor a menor ELO. Lo ven el socio y el administrador.
 * Observa al gestor de academias: si un resultado cambia el ELO, la tabla se reordena sola.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PRanking extends JPanel implements Observer, ActionListener {

	private FAcademias ventana;

	private JComboBox<Disciplina> cDisciplina;
	private ModeloTabla modelo;

	public PRanking(FAcademias ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: filtro de disciplina
		JPanel pFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		this.cDisciplina = new JComboBox<Disciplina>();
		for (Disciplina disciplina : ventana.getDisciplinas()) {
			this.cDisciplina.addItem(disciplina);
		}
		this.cDisciplina.addActionListener(this);
		pFiltro.add(new JLabel("Disciplina"));
		pFiltro.add(this.cDisciplina);
		this.add(pFiltro, BorderLayout.NORTH);

		// CENTER: tabla del ranking
		this.modelo = new ModeloTabla(new String[] { "Puesto", "Socio", "Nivel", "ELO", "Partidos jugados" });
		JTable tabla = new JTable(this.modelo);
		ModeloTabla.ajustarAnchos(tabla, new int[] { 50, 220, 110, 60, 110 });
		this.add(new JScrollPane(tabla), BorderLayout.CENTER);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		Disciplina disciplina = (Disciplina) this.cDisciplina.getSelectedItem();
		if (disciplina == null) {
			return;
		}
		try {
			List<Inscripcion> ranking = this.ventana.consultarRanking(disciplina);
			for (int i = 0; i < ranking.size(); i++) {
				Inscripcion inscripcion = ranking.get(i);
				this.modelo.agregarFila(new Object[] { i + 1, inscripcion.getSocio().getNombreCompleto(),
						inscripcion.getNivel(), inscripcion.getPuntajeELO(), inscripcion.getPartidos().size() });
			}
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		this.actualizar();
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
