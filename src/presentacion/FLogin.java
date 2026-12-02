package presentacion;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import controlador.Controlador;
import excepciones.AutenticacionException;
import excepciones.PersistenciaException;
import modelo.usuarios.Administrador;
import modelo.usuarios.Empleado;
import modelo.usuarios.Usuario;

/**
 * Inicio de sesión para todos los usuarios (HU-S01, HU-E01 y HU-A01).
 * Según el tipo de usuario abre la ventana de su rol. Aquí está el main del programa.
 */
@SuppressWarnings("serial")
public class FLogin extends JFrame implements ActionListener {

	private Controlador controlador;

	private JTextField tLogin;
	private JPasswordField tPassword;
	private JButton bIngresar;

	public FLogin(Controlador controlador) {
		this.controlador = controlador;
		this.setLayout(new BorderLayout());

		// NORTH: título
		JLabel lTitulo = new JLabel("Club Deportivo Séneca", SwingConstants.CENTER);
		lTitulo.setFont(lTitulo.getFont().deriveFont(Font.BOLD, 20f));
		lTitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
		this.add(lTitulo, BorderLayout.NORTH);

		// CENTER: login y contraseña
		JPanel pCampos = new JPanel(new GridLayout(2, 2, 5, 5));
		pCampos.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
		this.tLogin = new JTextField(15);
		this.tPassword = new JPasswordField(15);
		pCampos.add(new JLabel("Login"));
		pCampos.add(this.tLogin);
		pCampos.add(new JLabel("Contraseña"));
		pCampos.add(this.tPassword);
		this.add(pCampos, BorderLayout.CENTER);

		// SOUTH: botón; Enter en la contraseña también ingresa
		JPanel pSur = new JPanel();
		this.bIngresar = new JButton("Ingresar");
		this.bIngresar.addActionListener(this);
		this.tPassword.addActionListener(this);
		pSur.add(this.bIngresar);
		this.add(pSur, BorderLayout.SOUTH);

		this.setTitle("Iniciar sesión");
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);
		this.pack();
		this.setLocationRelativeTo(null);
		this.setVisible(true);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		this.ingresar();
	}

	private void ingresar() {
		String login = this.tLogin.getText().trim();
		String password = new String(this.tPassword.getPassword());
		try {
			Usuario usuario = this.controlador.iniciarSesion(login, password);
			this.abrirVentanaDelRol(usuario);
			this.dispose();
		} catch (AutenticacionException e) {
			// El mensaje no dice si falló el login o la contraseña
			JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo ingresar", JOptionPane.ERROR_MESSAGE);
			this.tPassword.setText("");
		}
	}

	private void abrirVentanaDelRol(Usuario usuario) {
		if (usuario instanceof Administrador) {
			new FAdministrador(this.controlador);
		} else if (usuario instanceof Empleado) {
			new FEmpleado(this.controlador);
		} else {
			// Socios y participantes externos
			new FSocio(this.controlador);
		}
	}

	public static void main(String[] args) {
		try {
			Controlador controlador = new Controlador();
			new FLogin(controlador);
		} catch (PersistenciaException e) {
			JOptionPane.showMessageDialog(null, "No se pudieron cargar los datos: " + e.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}
}
