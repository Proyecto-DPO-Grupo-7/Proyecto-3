package clubseneca.controlador;

import java.util.ArrayList;
import java.util.List;
import clubseneca.principal.ClubDeportivoSeneca;
import clubseneca.torneos.InscripcionTorneo;
import clubseneca.torneos.Torneo;
import clubseneca.torneos.TorneoCompetitivo;
import clubseneca.torneos.TorneoRecreativo;
import clubseneca.usuarios.Usuario;
import clubseneca.vista.componentes.Opcion;
import clubseneca.vista.paneles.PanelTorneos;

/** Controlador de las consultas, inscripciones y retiros de torneos individuales para socios, empleados e invitados. */
public class ControladorTorneosUsuario extends ControladorBase {
    private PanelTorneos panel;

    public ControladorTorneosUsuario(PanelTorneos panel, ClubDeportivoSeneca club, Usuario usuario) {
        super(club, usuario);
        this.panel = panel;
        panel.getTablaTorneos().getTabla().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalle();
            }
        });
        if (panel.getBotonInscribir() != null) {
            panel.getBotonInscribir().addActionListener(e -> inscribir());
        }
        if (panel.getBotonRetirar() != null) {
            panel.getBotonRetirar().addActionListener(e -> retirar());
        }
        refrescar();
    }

    public void refrescar() {
        Object seleccionado = panel.getTablaTorneos().getSeleccionado();
        List<Object[]> filas = new ArrayList<>();
        List<Torneo> torneos = club.getGestionTorneos().getTorneos();
        for (Torneo torneo : torneos) {
            String economia = "-";
            if (torneo instanceof TorneoRecreativo) {
                economia = "Bono " + Formato.dinero(((TorneoRecreativo) torneo).getValorBono());
            }
            if (torneo instanceof TorneoCompetitivo) {
                economia = "Tarifa " + Formato.dinero(((TorneoCompetitivo) torneo).getTarifaInscripcion());
            }
            boolean inscrito = false;
            for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
                if (inscripcion.contieneJugador(usuario)) {
                    inscrito = true;
                }
            }
            filas.add(new Object[] {torneo.getNombre(), torneo.getTipo(), torneo.getEstado(), Formato.fecha(torneo.getFecha()),
                Formato.clase(torneo), torneo.getCuposOcupados() + "/" + torneo.getCupos(), economia, inscrito ? "Sí" : "No"});
        }
        panel.getTablaTorneos().setDatos(new String[] {"Torneo", "Tipo", "Estado", "Fecha", "Clase", "Cupos", "Bono / tarifa", "Inscrito"}, filas, torneos);
        if (seleccionado != null) {
            int indice = torneos.indexOf(seleccionado);
            if (indice >= 0) {
                panel.getTablaTorneos().getTabla().setRowSelectionInterval(indice, indice);
            }
        }
        if (panel.getComboPareja() != null) {
            List<Opcion> opciones = new ArrayList<>();
            opciones.add(new Opcion("(sin pareja)", null));
            for (Usuario otro : club.getGestionUsuarios().getUsuarios()) {
                if (!otro.getLogin().equals(usuario.getLogin()) && !otro.esAdministrador()) {
                    opciones.add(new Opcion(Formato.descripcionUsuario(otro), otro));
                }
            }
            panel.getComboPareja().cargar(opciones);
        }
        mostrarDetalle();
    }

    private void mostrarDetalle() {
        Torneo torneo = (Torneo) panel.getTablaTorneos().getSeleccionado();
        panel.getAreaDetalle().setText(Formato.detalleTorneo(torneo));
        panel.getAreaDetalle().setCaretPosition(0);
    }

    private void inscribir() {
        Torneo torneo = (Torneo) panel.getTablaTorneos().getSeleccionado();
        if (torneo == null) {
            fallo(panel, "Selecciona un torneo de la tabla.");
            return;
        }
        if (!torneo.isIndividual()) {
            fallo(panel, "Los torneos colectivos los inscribe el administrador con el equipo.");
            return;
        }
        List<Usuario> jugadores = new ArrayList<>();
        jugadores.add(usuario);
        if (torneo.isDobles()) {
            Usuario pareja = (Usuario) panel.getComboPareja().getValor();
            if (pareja == null) {
                fallo(panel, "Este torneo es de dobles: elige tu pareja.");
                return;
            }
            jugadores.add(pareja);
        }
        InscripcionTorneo inscripcion = club.getGestionTorneos().inscribirIndividual(torneo, jugadores, club.getGestionDeportiva(), club.getGestionTurnos());
        if (inscripcion == null) {
            fallo(panel, "No se pudo inscribir: revisa nivel, turnos, cupos y elegibilidad.");
            return;
        }
        exito(panel, "Inscrito como " + inscripcion.getIdentificador() + ". Tarifa: " + Formato.dinero(inscripcion.getTarifa()));
        refrescar();
    }

    private void retirar() {
        Torneo torneo = (Torneo) panel.getTablaTorneos().getSeleccionado();
        if (torneo == null) {
            fallo(panel, "Selecciona un torneo de la tabla.");
            return;
        }
        boolean salio = false;
        for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
            if (inscripcion.contieneJugador(usuario)) {
                salio = club.getGestionTorneos().retirar(torneo, inscripcion.getIdentificador());
                break;
            }
        }
        if (!salio) {
            fallo(panel, "No se puede salir: no estás inscrito o el torneo ya inició.");
            return;
        }
        exito(panel, "Inscripción cancelada; el cupo quedó libre.");
        refrescar();
    }
}
