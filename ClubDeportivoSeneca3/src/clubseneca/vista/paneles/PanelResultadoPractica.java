package clubseneca.vista.paneles;

import javax.swing.JButton;
import clubseneca.vista.componentes.ComboOpciones;
import clubseneca.vista.componentes.PanelFormulario;
import clubseneca.vista.componentes.TablaDatos;

/**
 * Vista: registro del resultado de un partido de practica. La tabla es editable
 * (sets, games/puntos, aces, errores) y al confirmar se actualiza el ranking ELO.
 */
public class PanelResultadoPractica extends PanelFormulario {
    private ComboOpciones comboDisciplina;
    private ComboOpciones comboPartido;
    private JButton botonRegistrar;
    private TablaDatos tablaParticipantes;

    public PanelResultadoPractica() {
        super("Resultados de práctica", "Registra los sets ganados por cada participante; el ranking ELO se ajusta automáticamente.");
        comboDisciplina = combo("Disciplina");
        comboPartido = combo("Partido sin resultado");
        botonRegistrar = boton("Registrar resultado y actualizar ranking");
        tablaParticipantes = agregarTabla("Participantes (edita los valores en la tabla)");
    }

    public ComboOpciones getComboDisciplina() { return comboDisciplina; }
    public ComboOpciones getComboPartido() { return comboPartido; }
    public JButton getBotonRegistrar() { return botonRegistrar; }
    public TablaDatos getTablaParticipantes() { return tablaParticipantes; }
}
