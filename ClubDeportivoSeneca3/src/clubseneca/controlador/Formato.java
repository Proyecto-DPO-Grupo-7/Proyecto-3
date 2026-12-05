package clubseneca.controlador;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import clubseneca.torneos.EncuentroTorneo;
import clubseneca.torneos.InscripcionTorneo;
import clubseneca.torneos.Torneo;
import clubseneca.torneos.TorneoCompetitivo;
import clubseneca.torneos.TorneoRecreativo;
import clubseneca.usuarios.Usuario;

/** Utilidades de presentacion de textos (fechas, dinero, descripcion de torneos). */
public class Formato {

    public static String fecha(Date fecha) {
        if (fecha == null) {
            return "-";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(fecha);
    }

    public static String dinero(double valor) {
        NumberFormat formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
        return "$" + formato.format(Math.round(valor));
    }

    public static String decimal(double valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO"));
        formato.setMaximumFractionDigits(2);
        formato.setGroupingUsed(false);
        return formato.format(valor);
    }

    public static String siNo(boolean valor) {
        return valor ? "Sí" : "No";
    }

    public static String tipoUsuario(Usuario usuario) {
        if (usuario.esAdministrador()) return "Administrador";
        if (usuario.esSocio()) return "Socio";
        if (usuario.esEntrenador()) return "Entrenador";
        if (usuario.esFisioterapeuta()) return "Fisioterapeuta";
        if (usuario.esInvitadoTorneo()) {
            return "Invitado (" + ((clubseneca.usuarios.InvitadoTorneo) usuario).getTipo() + ")";
        }
        return "Usuario";
    }

    public static String descripcionUsuario(Usuario usuario) {
        return usuario.getLogin() + " (" + tipoUsuario(usuario) + ")";
    }

    public static String clase(Torneo torneo) {
        if (!torneo.isIndividual()) {
            return "Colectivo - " + torneo.getDeporte().getNombre() + " " + torneo.getCategoria().getNombre();
        }
        String modalidad = torneo.isDobles() ? "dobles" : "sencillos";
        return torneo.getDisciplina().getNombre() + " " + torneo.getNivel() + " (" + modalidad + ")";
    }

    public static String detalleTorneo(Torneo torneo) {
        if (torneo == null) {
            return "Selecciona un torneo para ver su detalle.";
        }
        StringBuilder texto = new StringBuilder();
        texto.append("Torneo: ").append(torneo.getNombre()).append("\n");
        texto.append("Tipo: ").append(torneo.getTipo()).append(" | Estado: ").append(torneo.getEstado())
             .append(" | Fecha: ").append(fecha(torneo.getFecha())).append("\n");
        texto.append("Clase: ").append(clase(torneo)).append("\n");
        texto.append("Cupos: ").append(torneo.getCuposOcupados()).append("/").append(torneo.getCupos())
             .append(" (preferenciales: ").append(torneo.getCuposPreferenciales()).append(")\n");
        if (torneo instanceof TorneoRecreativo) {
            texto.append("Bono para ganadores: ").append(dinero(((TorneoRecreativo) torneo).getValorBono())).append("\n");
        }
        if (torneo instanceof TorneoCompetitivo) {
            TorneoCompetitivo competitivo = (TorneoCompetitivo) torneo;
            texto.append("Inscripción: ").append(dinero(competitivo.getTarifaInscripcion()))
                 .append(" | Premio: ").append(Math.round(competitivo.getPorcentajePremio() * 100)).append(" % del recaudo")
                 .append(" | Recaudado: ").append(dinero(competitivo.getTotalRecaudado())).append("\n");
        }
        texto.append("\nParticipantes:\n");
        if (torneo.getInscripciones().isEmpty()) {
            texto.append("  (sin inscripciones)\n");
        }
        for (InscripcionTorneo actual : torneo.getInscripciones()) {
            texto.append("  - ").append(actual.getIdentificador()).append(" | Posición: ").append(actual.getPosicion())
                 .append(" | Tarifa: ").append(dinero(actual.getTarifa()));
            if (actual.isPreferencial()) {
                texto.append(" | Preferencial");
            }
            texto.append("\n");
        }
        texto.append("\nEncuentros:\n");
        if (torneo.getEncuentros().isEmpty()) {
            texto.append("  (sin encuentros)\n");
        }
        for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
            String marcador = "Pendiente";
            if (encuentro.isFinalizado()) {
                marcador = encuentro.getMarcadorPrimero() + " - " + encuentro.getMarcadorSegundo();
            }
            texto.append("  - ").append(fecha(encuentro.getFecha())).append(": ")
                 .append(encuentro.getPrimero().getIdentificador()).append(" vs ")
                 .append(encuentro.getSegundo().getIdentificador()).append(" -> ").append(marcador).append("\n");
        }
        if (torneo.getGanador() != null) {
            texto.append("\nGanador: ").append(torneo.getGanador().getIdentificador()).append("\n");
        }
        return texto.toString();
    }
}
