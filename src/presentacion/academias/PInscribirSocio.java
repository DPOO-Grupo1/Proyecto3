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
import modelo.usuarios.Socio;
import presentacion.ModeloTabla;

/**
 * El administrador inscribe a un socio en una academia y ve todas las inscripciones del club.
 */
@SuppressWarnings({ "serial", "deprecation" })
public class PInscribirSocio extends JPanel implements Observer, ActionListener {

	private FAcademias ventana;

	private JComboBox<Socio> cSocio;
	private JComboBox<Disciplina> cDisciplina;
	private JComboBox<Nivel> cNivel;
	private JButton bInscribir;
	private ModeloTabla modelo;

	public PInscribirSocio(FAcademias ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// NORTH: formulario
		JPanel pFormulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pFormulario.setBorder(BorderFactory.createTitledBorder("Inscribir a un socio en una academia"));
		this.cSocio = new JComboBox<Socio>();
		for (Socio socio : ventana.getSocios()) {
			this.cSocio.addItem(socio);
		}
		this.cDisciplina = new JComboBox<Disciplina>();
		for (Disciplina disciplina : ventana.getDisciplinas()) {
			this.cDisciplina.addItem(disciplina);
		}
		this.cNivel = new JComboBox<Nivel>(ventana.getNiveles());
		this.bInscribir = new JButton("Inscribir");
		this.bInscribir.addActionListener(this);
		pFormulario.add(new JLabel("Socio"));
		pFormulario.add(this.cSocio);
		pFormulario.add(new JLabel("Disciplina"));
		pFormulario.add(this.cDisciplina);
		pFormulario.add(new JLabel("Nivel"));
		pFormulario.add(this.cNivel);
		pFormulario.add(this.bInscribir);
		this.add(pFormulario, BorderLayout.NORTH);

		// CENTER: inscripciones del club, por disciplina
		this.modelo = new ModeloTabla(new String[] { "Disciplina", "Socio", "Id", "Nivel", "ELO" });
		JTable tabla = new JTable(this.modelo);
		ModeloTabla.ajustarAnchos(tabla, new int[] { 110, 220, 50, 110, 60 });
		JScrollPane scroll = new JScrollPane(tabla);
		scroll.setBorder(BorderFactory.createTitledBorder("Inscripciones del club"));
		this.add(scroll, BorderLayout.CENTER);

		this.actualizar();
	}

	public void actualizar() {
		this.modelo.limpiar();
		for (Disciplina disciplina : this.ventana.getDisciplinas()) {
			for (Inscripcion inscripcion : disciplina.getInscripciones()) {
				Socio socio = inscripcion.getSocio();
				this.modelo.agregarFila(new Object[] { disciplina, socio.getNombreCompleto(), socio.getSocioID(),
						inscripcion.getNivel(), inscripcion.getPuntajeELO() });
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.bInscribir) {
			try {
				Socio socio = (Socio) this.cSocio.getSelectedItem();
				Inscripcion inscripcion = this.ventana.inscribir(socio, (Disciplina) this.cDisciplina.getSelectedItem(),
						(Nivel) this.cNivel.getSelectedItem());
				this.ventana.mostrarMensaje(socio.getNombreCompleto() + " quedó inscrito en " + inscripcion);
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
