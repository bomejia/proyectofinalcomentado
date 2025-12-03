/* 
   La clase VentanaEjecucionConcurrente es una ventana gráfica (JFrame) 
   que muestra la ejecución concurrente de los algoritmos de ordenamiento. 

   Funcionalidades:
   - Inicia la ejecución de los 12 hilos de comparación concurrente.
   - Muestra un contador regresivo en segundos.
   - Al terminar el tiempo, cambia el mensaje y genera el reporte final.
   - Evita abrir múltiples veces la ventana de resultados con un flag de control.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

import javax.swing.*; // Importa componentes gráficos de Swing
import java.awt.*;    // Importa clases de diseño gráfico (layouts, colores, fuentes)

public class VentanaEjecucionConcurrenteC extends JFrame { // Clase que extiende JFrame

    private final JLabel lblContador; // Etiqueta para mostrar el contador regresivo
    private final JLabel lblSegundos; // Etiqueta para mostrar la palabra "Segundos"
    private final int segundos; // Tiempo total de ejecución en segundos
    private final char caso; // Opción seleccionada (A, B, C o D)
    private StatsCollectorC stats; // Objeto para recolectar estadísticas
    private boolean reporteMostrado = false; // Flag para evitar abrir reporte más de una vez

    // Constructor que recibe la opción seleccionada y el tiempo en segundos
    public VentanaEjecucionConcurrenteC(char caso, int segundos) {
        this.segundos = segundos; // Inicializa tiempo
        this.caso = caso; // Inicializa opción

        setTitle("Ejecución concurrente"); // Título de la ventana
        setSize(600, 400); // Tamaño de la ventana
        setLocationRelativeTo(null); // Centra la ventana en pantalla
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana
        setLayout(new BorderLayout()); // Layout principal

        // Panel superior (negro) con título
        JPanel panelSuperior = new JPanel();
        panelSuperior.setBackground(Color.BLACK);
        panelSuperior.setPreferredSize(new Dimension(600, 100));
        JLabel lblTitulo = new JLabel("Iniciando ejecución concurrente con 12 hilos...");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        panelSuperior.setLayout(new BorderLayout());
        panelSuperior.add(lblTitulo, BorderLayout.CENTER);
        add(panelSuperior, BorderLayout.NORTH);

        // Panel inferior (gris) con contador
        JPanel panelInferior = new JPanel();
        panelInferior.setBackground(Color.LIGHT_GRAY);
        panelInferior.setLayout(new BoxLayout(panelInferior, BoxLayout.Y_AXIS));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(40, 0, 40, 0));

        lblContador = new JLabel(String.valueOf(segundos)); // Inicializa contador con segundos
        lblContador.setFont(new Font("Arial", Font.BOLD, 80)); // Fuente grande
        lblContador.setAlignmentX(Component.CENTER_ALIGNMENT); // Centrado
        lblContador.setForeground(Color.WHITE); // Texto blanco
        lblContador.setOpaque(true); // Fondo visible
        lblContador.setBackground(Color.DARK_GRAY); // Fondo gris oscuro

        lblSegundos = new JLabel("Segundos"); // Inicializa etiqueta de segundos
        lblSegundos.setFont(new Font("Arial", Font.PLAIN, 24));
        lblSegundos.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelInferior.add(lblContador);
        panelInferior.add(Box.createVerticalStrut(10)); // Espacio vertical
        panelInferior.add(lblSegundos);

        add(panelInferior, BorderLayout.CENTER);

        // Iniciar ejecución y cuenta regresiva
        ejecutarPruebaConcurrente(); // Lanza hilos concurrentes
        iniciarCuentaRegresiva(); // Inicia temporizador visual
    }

    // Método que ejecuta la prueba concurrente en un hilo separado
    private void ejecutarPruebaConcurrente() {
        new Thread(() -> {
            try {
                stats = MainC.runComparison(caso, segundos, new MainC.AlgorithmCollection()); // Ejecuta comparación concurrente
            } catch (InterruptedException ex) {
                ex.printStackTrace(); // Imprime error si ocurre
            }
        }).start(); // Inicia hilo
    }

    // Método que inicia la cuenta regresiva visual
    private void iniciarCuentaRegresiva() {
        Timer timer = new Timer(1000, e -> { // Temporizador que se ejecuta cada segundo
            int actual = Integer.parseInt(lblContador.getText()); // Obtiene valor actual del contador
            actual--; // Resta un segundo

            if (actual <= 0) { // Si el tiempo terminó
                ((Timer) e.getSource()).stop(); // Detiene temporizador

                // Mensaje final claro
                lblContador.setText("⏱ Tiempo terminado! Generando reporte...");
                lblContador.setFont(new Font("Arial", Font.BOLD, 20));
                lblContador.setHorizontalAlignment(SwingConstants.CENTER);

                // Cambiar texto inferior
                lblSegundos.setText("Por favor espere.");

                // Esperar 1 segundo antes de mostrar VentanaFinal
                new Timer(1000, e2 -> {
                    if (stats != null && !reporteMostrado) { // Si hay estadísticas y aún no se mostró reporte
                        reporteMostrado = true; // Marca que ya se abrió
                        new VentanasResultadosC.VentanaFinal(segundos, stats).setVisible(true); // Abre ventana final
                        SwingUtilities.getWindowAncestor(lblContador).dispose(); // Cierra ventana actual
                    }
                }).start();

            } else { // Mientras aún queda tiempo
                lblContador.setText(String.valueOf(actual)); // Actualiza contador
                lblSegundos.setText("Segundos"); // Mantiene etiqueta
            }
        });
        timer.start(); // Inicia temporizador
    }
}
