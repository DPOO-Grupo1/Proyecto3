package presentacion.academias;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import excepciones.ClubException;
import modelo.academias.Disciplina;
import modelo.academias.Inscripcion;
import modelo.academias.Nivel;
import presentacion.ModeloTabla;

/**
 * Perfil del socio en las academias: nivel, ELO y puesto en el ranking de cada disciplina (HU-S06),
 * y el formulario para inscribirse en una academia nueva (HU-S02).
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PMisAcademias extends JPanel implements Observer, ActionListener {

	private FAcademiasSocio ventana;

	private JComboBox<Disciplina> cDisciplina;
	private JComboBox<Nivel> cNivel;
	private JButton bInscribirme;
	private ModeloTabla modelo;

	public PMisAcademias(FAcademiasSocio ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: inscribirse
		JPanel pInscribir = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pInscribir.setBorder(BorderFactory.createTitledBorder("Inscribirme en una academia"));
		this.cDisciplina = new JComboBox<Disciplina>();
		for (Disciplina disciplina : ventana.getDisciplinas()) {
			this.cDisciplina.addItem(disciplina);
		}
		this.cNivel = new JComboBox<Nivel>(ventana.getNiveles());
		this.bInscribirme = new JButton("Inscribirme");
		this.bInscribirme.addActionListener(this);
		pInscribir.add(new JLabel("Disciplina"));
		pInscribir.add(this.cDisciplina);
		pInscribir.add(new JLabel("Nivel"));
		pInscribir.add(this.cNivel);
		pInscribir.add(this.bInscribirme);
		this.add(pInscribir, BorderLayout.NORTH);

		// CENTER: mis inscripciones
		this.modelo = new ModeloTabla(new String[] { "Disciplina", "Nivel", "ELO", "Puesto en el ranking", "Partidos jugados" });
		JTable tabla = new JTable(this.modelo);
		JScrollPane scroll = new JScrollPane(tabla);
		scroll.setBorder(BorderFactory.createTitledBorder("Mis inscripciones"));
		this.add(scroll, BorderLayout.CENTER);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		try {
			for (Inscripcion inscripcion : this.ventana.consultarPerfil()) {
				// HU-S06: puesto entre los inscritos y aviso si todavía no ha jugado
				Disciplina disciplina = inscripcion.getDisciplina();
				int puesto = this.ventana.consultarPosicion(disciplina);
				int jugados = inscripcion.getPartidos().size();
				this.modelo.agregarFila(new Object[] { disciplina, inscripcion.getNivel(), inscripcion.getPuntajeELO(),
						puesto + " de " + disciplina.getInscripciones().size(),
						jugados == 0 ? "sin partidos" : String.valueOf(jugados) });
			}
		} catch (ClubException e) {
			this.ventana.mostrarError(e);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.bInscribirme) {
			try {
				Inscripcion inscripcion = this.ventana.inscribirme((Disciplina) this.cDisciplina.getSelectedItem(),
						(Nivel) this.cNivel.getSelectedItem());
				this.ventana.mostrarMensaje("Quedó inscrito en " + inscripcion);
			} catch (ClubException ex) {
				this.ventana.mostrarError(ex);
			}
		}
	}

	@Override
	public void update(Observable o, Object arg) {
		this.actualizar();
	}
}
