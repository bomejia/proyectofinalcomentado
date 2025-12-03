/* 
   La clase VentanaConfirmacionDatos es una ventana gráfica (JFrame) 
   que confirma con el usuario la configuración elegida para la prueba. 

   Funcionalidades:
   - Muestra un resumen de la opción seleccionada (A, B, C o D) y el tiempo en segundos.
   - Presenta un ícono de confirmación y un mensaje claro.
   - Ofrece dos botones:
       * "Sí, empieza la prueba" → abre la ventana VentanaEjecucionConcurrente con los parámetros elegidos.
       * "No, quiero cambiar algo" → regresa a la ventana VentanaConfiguracionEjecucion.
   - El botón "Sí" también se activa con la tecla Enter para mayor accesibilidad.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

import javax.swing.*; // Importa componentes gráficos de Swing
import java.awt.*;    // Importa clases de diseño gráfico (layouts, colores, fuentes)

public class VentanaConfirmacionDatosC extends JFrame { // Clase que extiende JFrame

    // Constructor que recibe la opción seleccionada (caso) y el tiempo en segundos
    public VentanaConfirmacionDatosC(char caso, int segundos) {
        setTitle("Confirmación de configuración"); // Título de la ventana
        setSize(600, 300); // Tamaño de la ventana
        setLocationRelativeTo(null); // Centra la ventana en pantalla
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana al salir

        // Traduce la opción seleccionada a una descripción legible
        String descripcionCaso = switch (caso) {
            case 'A' -> "100 elementos aleatorios";
            case 'B' -> "50,000 elementos aleatorios";
            case 'C' -> "100,000 elementos aleatorios";
            case 'D' -> "100,000 elementos aleatorios solo números del 1 al 5";
            default -> "Configuración desconocida";
        };

        // Panel principal con BoxLayout vertical
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); // Componentes en columna
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40)); // Márgenes internos

        // Ícono de confirmación (pregunta)
        Icon iconoPregunta = UIManager.getIcon("OptionPane.questionIcon"); // Ícono estándar de pregunta
        JLabel iconoLabel = new JLabel(iconoPregunta); // Etiqueta con el ícono
        iconoLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Centrado horizontal
        panel.add(iconoLabel);

        panel.add(Box.createVerticalStrut(20)); // Espacio vertical

        // Título de confirmación
        JLabel titulo = new JLabel("¿Deseas ejecutar la prueba con:");
        titulo.setFont(new Font("Arial", Font.BOLD, 18)); // Fuente grande y negrita
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT); // Centrado
        panel.add(titulo);

        panel.add(Box.createVerticalStrut(20)); // Espacio vertical

        // Detalle de configuración seleccionada
        JLabel detalle = new JLabel(descripcionCaso + " por " + segundos + " segundos");
        detalle.setFont(new Font("Arial", Font.PLAIN, 16)); // Fuente normal
        detalle.setForeground(new Color(0, 128, 0)); // Verde oscuro para resaltar
        detalle.setAlignmentX(Component.CENTER_ALIGNMENT); // Centrado
        panel.add(detalle);

        panel.add(Box.createVerticalStrut(30)); // Espacio vertical

        // Panel para botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)); // Botones centrados con espacio

        // Botón "Sí"
        JButton btnSi = new JButton("Sí, empieza la prueba");
        btnSi.setFont(new Font("Arial", Font.BOLD, 14)); // Fuente negrita
        btnSi.addActionListener(e -> { // Acción al hacer clic
            new VentanaEjecucionConcurrenteC(caso, segundos).setVisible(true); // Abre ventana de ejecución
            this.dispose(); // Cierra ventana actual
        });

        // 👉 Esta línea hace que Enter ejecute el botón "Sí"
        getRootPane().setDefaultButton(btnSi);

        // Botón "No"
        JButton btnNo = new JButton("No, quiero cambiar algo");
        btnNo.setFont(new Font("Arial", Font.PLAIN, 14)); // Fuente normal
        btnNo.addActionListener(e -> { // Acción al hacer clic
            new VentanaConfiguracionEjecucionC().setVisible(true); // Regresa a ventana de configuración
            this.dispose(); // Cierra ventana actual
        });

        // Añadir botones al panel
        botones.add(btnSi);
        botones.add(btnNo);
        panel.add(botones);

        // Añadir panel principal a la ventana
        add(panel);
    }
}
