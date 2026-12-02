package presentacion.torneos;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import excepciones.ClubException;
import excepciones.DatoInvalidoException;
import modelo.academias.Disciplina;
import modelo.academias.Modalidad;
import modelo.academias.Nivel;
import modelo.deportes.Categoria;
import modelo.deportes.DeporteEquipo;
import modelo.deportes.Equipo;
import modelo.torneos.BonoDescuento;
import modelo.torneos.Competitivo;
import modelo.torneos.EliminacionDirecta;
import modelo.torneos.EncuentroTorneo;
import modelo.torneos.EstadoTorneo;
import modelo.torneos.FormatoTorneo;
import modelo.torneos.InscripcionEquipo;
import modelo.torneos.InscripcionTorneo;
import modelo.torneos.Recreativo;
import modelo.torneos.TipoTorneo;
import modelo.torneos.TodosContraTodos;
import modelo.torneos.Torneo;
import modelo.torneos.TorneoConjunto;
import modelo.usuarios.ParticipanteExterno;
import presentacion.PFormulario;

/**
 * Acciones del administrador sobre los torneos. Las de crear y registrar externos no necesitan selección;
 * las demás trabajan sobre el torneo, la inscripción o el encuentro seleccionados.
 */
@SuppressWarnings("serial")
public class PBotonesTorneosAdministrador extends JPanel implements ActionListener {

	private static final String RECREATIVO = "Recreativo (bono de descuento)";
	private static final String COMPETITIVO = "Competitivo (tarifa y premio en efectivo)";
	private static final String TODOS_CONTRA_TODOS = "Todos contra todos";
	private static final String ELIMINACION = "Eliminación directa";

	private FTorneosAdministrador ventana;

	private JButton bCrearConjunto;
	private JButton bCrearIndividual;
	private JButton bExterno;
	private JButton bInscribirEquipo;
	private JButton bRetirar;
	private JButton bLiberar;
	private JButton bIniciar;
	private JButton bResultado;

	// Campos del formulario de crear torneo; se usan para los dos tipos
	private JTextField tNombre;
	private JTextField tFecha;
	private JTextField tCupos;
	private JComboBox<String> cTipo;
	private JTextField tBono;
	private JTextField tTarifa;
	private JComboBox<String> cFormato;

	public PBotonesTorneosAdministrador(FTorneosAdministrador ventana) {
		this.ventana = ventana;
		this.setLayout(new GridLayout(2, 4, 5, 5));
		this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

		this.bCrearConjunto = this.crearBoton("Crear torneo de conjunto");
		this.bCrearIndividual = this.crearBoton("Crear torneo individual");
		this.bExterno = this.crearBoton("Registrar participante externo");
		this.bInscribirEquipo = this.crearBoton("Inscribir equipo");
		this.bRetirar = this.crearBoton("Retirar inscripción seleccionada");
		this.bLiberar = this.crearBoton("Liberar cupos preferenciales");
		this.bIniciar = this.crearBoton("Iniciar torneo");
		this.bResultado = this.crearBoton("Registrar resultado del encuentro");
	}

	private JButton crearBoton(String texto) {
		JButton boton = new JButton(texto);
		boton.addActionListener(this);
		this.add(boton);
		return boton;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			if (e.getSource() == this.bCrearConjunto) {
				this.crearConjunto();
			} else if (e.getSource() == this.bCrearIndividual) {
				this.crearIndividual();
			} else if (e.getSource() == this.bExterno) {
				this.registrarExterno();
			} else {
				// Las demás acciones son sobre el torneo seleccionado
				Torneo torneo = this.ventana.getTorneoSeleccionado();
				if (torneo == null) {
					throw new DatoInvalidoException("Seleccione un torneo de la lista");
				}
				if (e.getSource() == this.bInscribirEquipo) {
					this.inscribirEquipo(torneo);
				} else if (e.getSource() == this.bRetirar) {
					this.retirar(torneo);
				} else if (e.getSource() == this.bLiberar) {
					this.ventana.liberarCupos(torneo);
					this.ventana.mostrarMensaje("Ahora hay " + torneo.getCuposRegularesLibres() + " cupos regulares libres");
				} else if (e.getSource() == this.bIniciar) {
					this.iniciar(torneo);
				} else if (e.getSource() == this.bResultado) {
					this.registrarResultado(torneo);
				}
			}
		} catch (ClubException ex) {
			this.ventana.mostrarError(ex);
		}
	}

	// Campos comunes a los dos tipos de torneo (HU-TI01)
	private void agregarCamposComunes(PFormulario formulario, String textoCupos) {
		this.tNombre = new JTextField(15);
		this.tFecha = new JTextField(this.ventana.getFechaActual().plusDays(14).toString(), 10);
		this.tCupos = new JTextField(4);
		this.cTipo = new JComboBox<String>();
		this.cTipo.addItem(RECREATIVO);
		this.cTipo.addItem(COMPETITIVO);
		this.tBono = new JTextField("20", 4);
		this.tTarifa = new JTextField(8);
		this.cFormato = new JComboBox<String>();
		this.cFormato.addItem(TODOS_CONTRA_TODOS);
		this.cFormato.addItem(ELIMINACION);
		formulario.agregar("Nombre", this.tNombre);
		formulario.agregar("Día del torneo (AAAA-MM-DD)", this.tFecha);
		formulario.agregar(textoCupos, this.tCupos);
		formulario.agregar("Tipo", this.cTipo);
		formulario.agregar("Porcentaje del bono (recreativo)", this.tBono);
		formulario.agregar("Tarifa por inscripción (competitivo)", this.tTarifa);
		formulario.agregar("Formato", this.cFormato);
	}

	private TipoTorneo leerTipo() throws DatoInvalidoException {
		if (RECREATIVO.equals(this.cTipo.getSelectedItem())) {
			return new Recreativo(PFormulario.leerEntero(this.tBono, "El porcentaje del bono"));
		}
		return new Competitivo(PFormulario.leerDecimal(this.tTarifa, "La tarifa"));
	}

	private FormatoTorneo leerFormato() {
		if (ELIMINACION.equals(this.cFormato.getSelectedItem())) {
			return new EliminacionDirecta();
		}
		return new TodosContraTodos();
	}

	private void crearConjunto() throws ClubException {
		JComboBox<DeporteEquipo> cDeporte = new JComboBox<DeporteEquipo>();
		for (DeporteEquipo deporte : this.ventana.getDeportes()) {
			cDeporte.addItem(deporte);
		}
		JComboBox<Categoria> cCategoria = new JComboBox<Categoria>();
		for (Categoria categoria : this.ventana.getCategorias()) {
			cCategoria.addItem(categoria);
		}
		PFormulario formulario = new PFormulario();
		formulario.agregar("Deporte", cDeporte);
		formulario.agregar("Categoría", cCategoria);
		this.agregarCamposComunes(formulario, "Número de equipos (cupos)");
		if (!formulario.mostrar(this.ventana, "Crear torneo de conjunto")) {
			return;
		}
		Torneo torneo = this.ventana.crearTorneoConjunto(PFormulario.leerTexto(this.tNombre, "el nombre"),
				PFormulario.leerFecha(this.tFecha, "El día del torneo"),
				PFormulario.leerEntero(this.tCupos, "Los cupos"), (DeporteEquipo) cDeporte.getSelectedItem(),
				(Categoria) cCategoria.getSelectedItem(), this.leerTipo(), this.leerFormato());
		this.ventana.mostrarMensaje("Se creó " + torneo.getNombre());
	}

	private void crearIndividual() throws ClubException {
		JComboBox<Disciplina> cDisciplina = new JComboBox<Disciplina>();
		for (Disciplina disciplina : this.ventana.getDisciplinas()) {
			cDisciplina.addItem(disciplina);
		}
		JComboBox<Nivel> cNivel = new JComboBox<Nivel>(Nivel.values());
		JComboBox<Modalidad> cModalidad = new JComboBox<Modalidad>(Modalidad.values());
		PFormulario formulario = new PFormulario();
		formulario.agregar("Disciplina", cDisciplina);
		formulario.agregar("Nivel", cNivel);
		formulario.agregar("Modalidad", cModalidad);
		this.agregarCamposComunes(formulario, "Cupos (jugadores o parejas)");
		if (!formulario.mostrar(this.ventana, "Crear torneo individual")) {
			return;
		}
		Torneo torneo = this.ventana.crearTorneoIndividual(PFormulario.leerTexto(this.tNombre, "el nombre"),
				PFormulario.leerFecha(this.tFecha, "El día del torneo"),
				PFormulario.leerEntero(this.tCupos, "Los cupos"), (Disciplina) cDisciplina.getSelectedItem(),
				(Nivel) cNivel.getSelectedItem(), (Modalidad) cModalidad.getSelectedItem(), this.leerTipo(),
				this.leerFormato());
		this.ventana.mostrarMensaje("Se creó " + torneo.getNombre());
	}

	// HU-TI02
	private void registrarExterno() throws ClubException {
		JTextField tNombreExterno = new JTextField(12);
		JTextField tApellidos = new JTextField(12);
		JTextField tDocumento = new JTextField(12);
		JCheckBox cbEstudiante = new JCheckBox("Es estudiante de la universidad");
		JTextField tLogin = new JTextField(10);
		JPasswordField tPassword = new JPasswordField(10);
		PFormulario formulario = new PFormulario();
		formulario.agregar("Nombre", tNombreExterno);
		formulario.agregar("Apellidos", tApellidos);
		formulario.agregar("Documento", tDocumento);
		formulario.agregar("", cbEstudiante);
		formulario.agregar("Login", tLogin);
		formulario.agregar("Contraseña", tPassword);
		if (!formulario.mostrar(this.ventana, "Registrar participante externo")) {
			return;
		}
		ParticipanteExterno externo = this.ventana.registrarExterno(PFormulario.leerTexto(tLogin, "el login"),
				new String(tPassword.getPassword()), PFormulario.leerTexto(tNombreExterno, "el nombre"),
				PFormulario.leerTexto(tApellidos, "los apellidos"), PFormulario.leerTexto(tDocumento, "el documento"),
				cbEstudiante.isSelected());
		this.ventana.mostrarMensaje("Se registró " + externo + ". Puede entrar con su login.");
	}

	// HU-TI04
	private void inscribirEquipo(Torneo torneo) throws ClubException {
		if (!(torneo instanceof TorneoConjunto)) {
			throw new DatoInvalidoException("En " + torneo.getNombre() + " se inscriben jugadores, no equipos");
		}
		List<Equipo> candidatos = this.ventana.getEquiposPara((TorneoConjunto) torneo);
		if (candidatos.isEmpty()) {
			throw new DatoInvalidoException("No hay equipos de " + torneo.getDescripcion());
		}
		Object elegido = JOptionPane.showInputDialog(this.ventana, "Equipo", "Inscribir en " + torneo.getNombre(),
				JOptionPane.QUESTION_MESSAGE, null, candidatos.toArray(), candidatos.get(0));
		if (elegido == null) {
			return;
		}
		InscripcionEquipo inscripcion = this.ventana.inscribirEquipo(torneo, (Equipo) elegido);
		this.ventana.mostrarMensaje(inscripcion.getNombre() + " quedó inscrito con un cupo "
				+ (inscripcion.isPreferencial() ? "preferencial" : "regular") + ". Valor a pagar: $"
				+ (long) inscripcion.getValorPagado());
	}

	// HU-TI05
	private void retirar(Torneo torneo) throws ClubException {
		InscripcionTorneo inscripcion = this.ventana.getInscripcionSeleccionada();
		if (inscripcion == null) {
			throw new DatoInvalidoException("Seleccione una inscripción del torneo");
		}
		int respuesta = JOptionPane.showConfirmDialog(this.ventana, "¿Retirar a " + inscripcion.getNombre() + "?",
				"Retirar inscripción", JOptionPane.YES_NO_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			this.ventana.retirarInscripcion(torneo, inscripcion);
		}
	}

	// HU-TI07
	private void iniciar(Torneo torneo) throws ClubException {
		int respuesta = JOptionPane.showConfirmDialog(this.ventana,
				"Después de iniciar nadie se podrá inscribir ni salir. ¿Iniciar " + torneo.getNombre() + "?",
				"Iniciar torneo", JOptionPane.YES_NO_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			List<EncuentroTorneo> encuentros = this.ventana.iniciar(torneo);
			this.ventana.mostrarMensaje("El torneo está en curso con " + encuentros.size() + " encuentros");
		}
	}

	// HU-TI08
	private void registrarResultado(Torneo torneo) throws ClubException {
		EncuentroTorneo encuentro = this.ventana.getEncuentroSeleccionado();
		if (encuentro == null) {
			throw new DatoInvalidoException("Seleccione un encuentro del torneo");
		}
		JTextField tLocal = new JTextField(4);
		JTextField tVisitante = new JTextField(4);
		PFormulario formulario = new PFormulario();
		formulario.agregar(encuentro.getLocal().getNombre(), tLocal);
		formulario.agregar(encuentro.getVisitante().getNombre(), tVisitante);
		if (!formulario.mostrar(this.ventana, "Resultado del encuentro #" + encuentro.getNumero())) {
			return;
		}
		List<BonoDescuento> bonos = this.ventana.registrarResultado(torneo, encuentro,
				PFormulario.leerEntero(tLocal, "El marcador local"),
				PFormulario.leerEntero(tVisitante, "El marcador visitante"));
		String mensaje = "Resultado registrado";
		if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
			mensaje += ". El torneo terminó. " + torneo.getTipo().describirPremio(torneo);
			if (!bonos.isEmpty()) {
				mensaje += " Se entregaron " + bonos.size() + " bonos de descuento.";
			}
		}
		this.ventana.mostrarMensaje(mensaje);
	}
}
