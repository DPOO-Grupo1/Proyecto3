package presentacion.reportes;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import excepciones.ClubException;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.reportes.FiltroHistorial;
import modelo.reportes.Historial;
import modelo.usuarios.Entrenador;
import modelo.usuarios.Socio;
import presentacion.PFormulario;

/**
 * Historial global (RF28): partidos, prácticas, reservas y sesiones con filtros opcionales.
 * En cada combo, "Todos" significa sin filtro (null en FiltroHistorial).
 */
@SuppressWarnings("serial")
public class PHistorial extends JPanel implements ActionListener {

	private static final String TODOS = "Todos";

	private FReportes ventana;

	private JTextField tDesde;
	private JTextField tHasta;
	private JComboBox<Object> cSocio;
	private JComboBox<Object> cEntrenador;
	private JComboBox<Object> cEquipo;
	private JComboBox<Object> cDeporte;
	private JComboBox<Object> cCategoria;
	private JButton bConsultar;
	private JTextArea taResultado;

	public PHistorial(FReportes ventana) {
		this.ventana = ventana;
		this.setLayout(new BorderLayout());

		// WEST: filtros, uno por fila
		JPanel pFiltros = new JPanel(new GridLayout(0, 2, 5, 5));
		pFiltros.setBorder(BorderFactory.createTitledBorder("Filtros (vacío o Todos = sin filtro)"));
		this.tDesde = new JTextField();
		this.tHasta = new JTextField();
		this.cSocio = this.combo(ventana.getSocios());
		this.cEntrenador = this.combo(ventana.getEntrenadores());
		this.cEquipo = this.combo(ventana.getEquipos());
		this.cDeporte = this.combo(ventana.getDeportes());
		this.cCategoria = this.combo(ventana.getCategorias());
		this.bConsultar = new JButton("Consultar");
		this.bConsultar.addActionListener(this);

		pFiltros.add(new JLabel("Desde (aaaa-mm-dd)"));
		pFiltros.add(this.tDesde);
		pFiltros.add(new JLabel("Hasta (aaaa-mm-dd)"));
		pFiltros.add(this.tHasta);
		pFiltros.add(new JLabel("Socio"));
		pFiltros.add(this.cSocio);
		pFiltros.add(new JLabel("Entrenador"));
		pFiltros.add(this.cEntrenador);
		pFiltros.add(new JLabel("Equipo"));
		pFiltros.add(this.cEquipo);
		pFiltros.add(new JLabel("Deporte"));
		pFiltros.add(this.cDeporte);
		pFiltros.add(new JLabel("Categoría"));
		pFiltros.add(this.cCategoria);
		pFiltros.add(new JLabel());
		pFiltros.add(this.bConsultar);

		JPanel pIzquierda = new JPanel(new BorderLayout());
		pIzquierda.add(pFiltros, BorderLayout.NORTH);
		this.add(pIzquierda, BorderLayout.WEST);

		// CENTER: el resultado
		this.taResultado = new JTextArea();
		this.taResultado.setEditable(false);
		this.add(new JScrollPane(this.taResultado), BorderLayout.CENTER);
	}

	// Combo con "Todos" de primero y luego los elementos de la lista
	private JComboBox<Object> combo(List<?> elementos) {
		JComboBox<Object> combo = new JComboBox<Object>();
		combo.addItem(TODOS);
		for (Object elemento : elementos) {
			combo.addItem(elemento);
		}
		return combo;
	}

	// El valor escogido, o null si es "Todos"
	private Object valor(JComboBox<Object> combo) {
		if (TODOS.equals(combo.getSelectedItem())) {
			return null;
		}
		return combo.getSelectedItem();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			LocalDate desde = null;
			LocalDate hasta = null;
			if (!this.tDesde.getText().trim().isEmpty() || !this.tHasta.getText().trim().isEmpty()) {
				desde = PFormulario.leerFecha(this.tDesde, "La fecha desde");
				hasta = PFormulario.leerFecha(this.tHasta, "La fecha hasta");
			}
			FiltroHistorial filtro = new FiltroHistorial(desde, hasta, (Equipo) this.valor(this.cEquipo),
					(Socio) this.valor(this.cSocio), (Entrenador) this.valor(this.cEntrenador),
					(DeporteEquipo) this.valor(this.cDeporte), (Categoria) this.valor(this.cCategoria));
			Historial historial = this.ventana.consultarHistorial(filtro);

			String texto = this.seccion("Partidos internos y de competencia", historial.getPartidos());
			texto += this.seccion("Partidos de práctica", historial.getPartidosPractica());
			texto += this.seccion("Reservas", historial.getReservas());
			texto += this.seccion("Sesiones de entrenamiento", historial.getSesiones());
			this.taResultado.setText(texto);
			this.taResultado.setCaretPosition(0);
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	private String seccion(String titulo, List<?> elementos) {
		String texto = titulo + " (" + elementos.size() + "):\n";
		for (Object elemento : elementos) {
			texto += "   " + elemento + "\n";
		}
		return texto + "\n";
	}
}
