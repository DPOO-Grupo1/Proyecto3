package presentacion;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import controlador.Controlador;
import excepciones.PersistenciaException;

/**
 * Ventana principal de un rol (socio, empleado o administrador). Tiene un botón por área;
 * cada botón abre la ventana de esa área. Al cerrar sesión o salir se guardan los datos.
 */
@SuppressWarnings("serial")
public abstract class FRol extends JFrame implements ActionListener {

	protected Controlador controlador;

	private JLabel lBienvenida;
	private JButton bCerrarSesion;
	private JPanel pAreas;
	private ArrayList<JButton> bAreas;

	// Ventanas de área abiertas, por nombre de área, para no abrir dos iguales
	private HashMap<String, FArea> ventanasAbiertas;

	public FRol(Controlador controlador, String titulo) {
		this.controlador = controlador;
		this.bAreas = new ArrayList<JButton>();
		this.ventanasAbiertas = new HashMap<String, FArea>();
		this.setLayout(new BorderLayout());

		// NORTH: bienvenida y cerrar sesión
		JPanel pNorte = new JPanel(new BorderLayout());
		pNorte.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		this.lBienvenida = new JLabel("Bienvenido, " + controlador.getUsuario().getNombreCompleto());
		this.bCerrarSesion = new JButton("Cerrar sesión");
		this.bCerrarSesion.addActionListener(this);
		pNorte.add(this.lBienvenida, BorderLayout.CENTER);
		pNorte.add(this.bCerrarSesion, BorderLayout.EAST);
		this.add(pNorte, BorderLayout.NORTH);

		// CENTER: un botón por área, uno debajo del otro
		this.pAreas = new JPanel(new GridLayout(0, 1, 5, 5));
		this.pAreas.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
		this.crearAreas();
		this.add(this.pAreas, BorderLayout.CENTER);

		// Al cerrar con la X se guardan los datos antes de terminar
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);
		this.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				FRol.this.guardar();
			}
		});

		this.setTitle(titulo);
		this.setSize(420, 120 + 45 * this.bAreas.size());
		this.setLocationRelativeTo(null);
		this.setVisible(true);
	}

	// Lo que define cada rol

	/**
	 * Agrega con agregarArea(...) los botones de las áreas que ve este usuario.
	 */
	protected abstract void crearAreas();

	/**
	 * Crea la ventana del área elegida. Devuelve null si esa ventana todavía no existe.
	 */
	protected abstract FArea crearVentana(String area);

	protected void agregarArea(String area) {
		JButton bArea = new JButton(area);
		bArea.setActionCommand(area);
		bArea.addActionListener(this);
		this.bAreas.add(bArea);
		this.pAreas.add(bArea);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == this.bCerrarSesion) {
			this.cerrarSesion();
		} else {
			this.abrirArea(e.getActionCommand());
		}
	}

	private void abrirArea(String area) {
		// Si ya está abierta solo se trae al frente
		FArea abierta = this.ventanasAbiertas.get(area);
		if (abierta != null && abierta.isVisible()) {
			abierta.toFront();
			return;
		}
		FArea ventana = this.crearVentana(area);
		if (ventana == null) {
			JOptionPane.showMessageDialog(this, "La ventana de " + area + " todavía está en construcción.",
					area, JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		this.ventanasAbiertas.put(area, ventana);
	}

	private void cerrarSesion() {
		this.guardar();
		for (FArea ventana : this.ventanasAbiertas.values()) {
			ventana.dispose();
		}
		this.controlador.cerrarSesion();
		this.dispose();
		new FLogin(this.controlador);
	}

	private void guardar() {
		try {
			this.controlador.guardar();
		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(this, "No se pudieron guardar los cambios: " + e.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}
}
