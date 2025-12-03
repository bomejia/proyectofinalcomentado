/* 
   La clase VentanasResultados agrupa varias ventanas gráficas (JFrames) 
   que muestran los resultados finales de las pruebas de comparación 
   de algoritmos de ordenamiento. 

   Incluye:
   - VentanaFinal: muestra reporte textual y ranking de algoritmos.
   - VentanaComplejidades: genera gráficas comparando tiempos con distintos tamaños.
   - VentanaComplejidadesLimitadas: similar, pero con datos limitados (valores 1–5).
   - VentanaTop4, VentanaMid4, VentanaBottom4: muestran gráficas de los algoritmos más rápidos,
     intermedios y más lentos respectivamente.
   - Métodos auxiliares runComparisonMultiSizes y runComparisonMultiSizesLimitados para ejecutar
     comparaciones automáticas en múltiples tamaños de entrada.
*/

package ed_proyectofinalcomentado;

import ed_proyectofinalcomentado.MainC.AlgorithmCollection; // Importa colección de algoritmos; 
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*; // Componentes gráficos
import java.util.*; // Utilidades de colecciones
import java.util.concurrent.CountDownLatch; // Sincronización de hilos
import java.util.stream.Collectors; // Streams para ordenar y filtrar
import org.jfree.chart.*; // Librería JFreeChart para gráficas
import org.jfree.chart.plot.CategoryPlot; // Plot de categorías
import org.jfree.chart.renderer.category.LineAndShapeRenderer; // Renderizador de líneas
import org.jfree.data.category.DefaultCategoryDataset; // Dataset para gráficas

public class VentanasResultadosC {

   /* ----------------------- Ventana Final ------------------------------ */
   public static class VentanaFinal extends JFrame {
       public VentanaFinal(int segundos, StatsCollectorC stats) {
           setTitle("Métodos de clasificación");
           setSize(1200, 800);
           setLocationRelativeTo(null);
           setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

           JPanel root = new JPanel(new BorderLayout(16, 16));
           root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

           // Encabezado
           JPanel header = new JPanel();
           header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

           JLabel titulo = new JLabel("Prueba completada con éxito", SwingConstants.CENTER);
           titulo.setFont(new Font("Arial", Font.BOLD, 24));
           titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

           String subtituloTexto = stats.getChosenSize() + " elementos aleatorios por " + segundos + " segundos";
           JLabel subtitulo = new JLabel(subtituloTexto, SwingConstants.CENTER);
           subtitulo.setFont(new Font("Arial", Font.PLAIN, 16));
           subtitulo.setForeground(Color.DARK_GRAY);
           subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

           header.add(titulo);
           header.add(Box.createVerticalStrut(6));
           header.add(subtitulo);

           root.add(header, BorderLayout.NORTH);

           // Área central con resultados
           JTextArea area = new JTextArea();
           area.setEditable(false);
           area.setFont(new Font("Monospaced", Font.PLAIN, 14));

           StringBuilder sb = new StringBuilder();
           sb.append("\n📊 Reporte por función:\n\n");
           for (String clave : stats.getAllKeys()) {
               int count = stats.getCount(clave);
               long total = stats.getTotalTime(clave);
               double avg = stats.getAverage(clave);
               String avgStr = Double.isNaN(avg) ? "N/A" : String.format("%.3f ms", avg);
               sb.append(String.format("%-14s → Count: %4d | Total: %6d ms | Promedio: %8s\n",
                       clave, count, total, avgStr));
           }

           // Ranking por promedio
           sb.append("\n🏆 Ranking por promedio (menor es más eficiente):\n\n");
           Map<String, Double> map = new HashMap<>();
           for (String clave : stats.getAllKeys()) {
               double avg = stats.getCount(clave) > 0 ? stats.getAverage(clave) : Double.POSITIVE_INFINITY;
               map.put(clave, avg);
           }

           List<Map.Entry<String, Double>> ordenados = map.entrySet().stream()
                   .sorted(Map.Entry.comparingByValue())
                   .collect(Collectors.toList());

           int rank = 1;
           for (Map.Entry<String, Double> entry : ordenados) {
               String clave = entry.getKey();
               double valor = entry.getValue();
               String avgStr = (valor == Double.POSITIVE_INFINITY) ? "N/A" : String.format("%.3f ms", valor);
               sb.append(String.format("%2d. %-14s → %8s\n", rank++, clave, avgStr));
           }

           // Complejidades teóricas
           sb.append("\n📘 Complejidades teóricas:\n\n");
           sb.append("BubbleSort, SelectionSort, InsertionSort → O(n²)\n");
           sb.append("ShellSort → O(n log² n)\n");
           sb.append("MergeSort → O(n log n)\n");
           sb.append("QuickSort → O(n log n) promedio, O(n²) peor caso\n");

           area.setText(sb.toString());
           area.setCaretPosition(0);

           JScrollPane scroll = new JScrollPane(area);
           root.add(scroll, BorderLayout.CENTER);

           // Botonera inferior
           JPanel botones = new JPanel(new GridLayout(1, 4, 20, 10));

           JButton btnOtraPrueba = new JButton("Otra prueba");
           btnOtraPrueba.addActionListener(e -> {
               new VentanaConfiguracionEjecucionC().setVisible(true);
               this.dispose();
           });

           JButton btnComplejidades = new JButton("Comprobar complejidades teóricas");
           btnComplejidades.addActionListener(e -> {
               AlgorithmCollection algos = new AlgorithmCollection();
               new VentanaComplejidades(segundos, algos).setVisible(true);
           });

           JButton btnLimitados = new JButton("¿Qué pasa con #1–5?");
           btnLimitados.addActionListener(e -> {
               AlgorithmCollection algos = new AlgorithmCollection();
               new VentanaComplejidadesLimitadas(segundos, algos).setVisible(true);
           });

           JButton btnCerrar = new JButton("Cerrar programa");
           btnCerrar.addActionListener(e -> {
               JOptionPane.showMessageDialog(this, "Gracias por usar el programa. ¡Hasta pronto!");
               System.exit(0);
           });

           botones.add(btnOtraPrueba);
           botones.add(btnComplejidades);
           botones.add(btnLimitados);
           botones.add(btnCerrar);

           root.add(botones, BorderLayout.SOUTH);
           setContentPane(root);
       }
   }
/* ----------------------- Ventana Complejidades ------------------------------ */
public static class VentanaComplejidades extends JFrame {
    public VentanaComplejidades(int segundos, AlgorithmCollection algos) {
        setTitle("Comprobación de complejidades teóricas"); // Título de la ventana
        setSize(1200, 800); // Tamaño
        setLocationRelativeTo(null); // Centrada
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana

        JPanel root = new JPanel(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("Resultados de comprobación teórica", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        root.add(titulo, BorderLayout.NORTH);

        // Panel central con mensaje de carga
        JPanel center = new JPanel(new BorderLayout());
        JLabel loading = new JLabel("Cargando resultados…", SwingConstants.CENTER);
        center.add(loading, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        setContentPane(root);

        // SwingWorker para ejecutar en segundo plano
        SwingWorker<StatsCollectorC, Void> worker = new SwingWorker<>() {
            @Override
            protected StatsCollectorC doInBackground() throws Exception {
                return runComparisonMultiSizes(segundos, algos); // Ejecuta comparación en múltiples tamaños
            }

            @Override
            protected void done() {
                try {
                    StatsCollectorC stats = get(); // Obtiene resultados

                    // Dataset para gráfica global
                    DefaultCategoryDataset datasetGlobal = new DefaultCategoryDataset();
                    for (String algoritmo : stats.getAllKeys()) {
                        List<Integer> ordenados = new ArrayList<>(stats.getSizesForKey(algoritmo));
                        Collections.sort(ordenados);
                        for (int tamaño : ordenados) {
                            double tiempo = stats.getAverageBySize(algoritmo, tamaño) * 1_000_000.0;
                            datasetGlobal.addValue(tiempo, algoritmo, String.valueOf(tamaño));
                        }
                    }

                    // Crear gráfica
                    JFreeChart chartGlobal = ChartFactory.createLineChart(
                            "Comparación global de algoritmos",
                            "Tamaño",
                            "Tiempo promedio (ns)",
                            datasetGlobal
                    );

                    CategoryPlot plot = chartGlobal.getCategoryPlot();
                    plot.setRenderer(new LineAndShapeRenderer()); // Renderizador de líneas

                    ChartPanel chartPanelGlobal = new ChartPanel(chartGlobal);
                    JPanel panelGrafica = new JPanel(new BorderLayout());
                    panelGrafica.add(chartPanelGlobal, BorderLayout.CENTER);

                    // Botones para ver Top4, Mid4, Bottom4
                    JButton btnTop4 = new JButton("Ver top 4");
                    btnTop4.addActionListener(e -> new VentanaTop4(stats).setVisible(true));

                    JButton btnMid4 = new JButton("Ver mid 4");
                    btnMid4.addActionListener(e -> new VentanaMid4(stats).setVisible(true));

                    JButton btnBottom4 = new JButton("Ver bottom 4");
                    btnBottom4.addActionListener(e -> new VentanaBottom4(stats).setVisible(true));

                    JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
                    panelBotones.add(btnTop4);
                    panelBotones.add(btnMid4);
                    panelBotones.add(btnBottom4);

                    panelGrafica.add(panelBotones, BorderLayout.SOUTH);

                    center.removeAll();
                    center.add(panelGrafica, BorderLayout.CENTER);
                    center.revalidate();
                    center.repaint();

                } catch (Exception e) {
                    center.removeAll();
                    center.add(new JLabel("Error: " + e.getMessage(), SwingConstants.CENTER), BorderLayout.CENTER);
                }
            }
        };
        worker.execute();
    }
}
/* ----------------------- Ventana Complejidades Limitadas ------------------------------ */
public static class VentanaComplejidadesLimitadas extends JFrame {
    public VentanaComplejidadesLimitadas(int segundos, AlgorithmCollection algos) {
        setTitle("Comprobación de complejidades teóricas (datos 1–5)");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("Resultados con datos limitados (1–5)", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        root.add(titulo, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        JLabel loading = new JLabel("Cargando resultados…", SwingConstants.CENTER);
        center.add(loading, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        setContentPane(root);

        SwingWorker<StatsCollectorC, Void> worker = new SwingWorker<>() {
            @Override
            protected StatsCollectorC doInBackground() throws Exception {
                return runComparisonMultiSizesLimitados(segundos, algos); // Ejecuta comparación con datos 1–5
            }

            @Override
            protected void done() {
                try {
                    StatsCollectorC stats = get();

                    DefaultCategoryDataset datasetGlobal = new DefaultCategoryDataset();
                    for (String algoritmo : stats.getAllKeys()) {
                        List<Integer> ordenados = new ArrayList<>(stats.getSizesForKey(algoritmo));
                        Collections.sort(ordenados);
                        for (int tamaño : ordenados) {
                            double tiempo = stats.getAverageBySize(algoritmo, tamaño) * 1_000_000.0;
                            datasetGlobal.addValue(tiempo, algoritmo, String.valueOf(tamaño));
                        }
                    }

                    JFreeChart chartGlobal = ChartFactory.createLineChart(
                            "Comparación global de algoritmos (datos 1–5)",
                            "Tamaño",
                            "Tiempo promedio (ns)",
                            datasetGlobal
                    );

                    CategoryPlot plot = chartGlobal.getCategoryPlot();
                    plot.setRenderer(new LineAndShapeRenderer());

                    ChartPanel chartPanelGlobal = new ChartPanel(chartGlobal);
                    JPanel panelGrafica = new JPanel(new BorderLayout());
                    panelGrafica.add(chartPanelGlobal, BorderLayout.CENTER);

                    // Botones Top4, Mid4, Bottom4
                    JButton btnTop4 = new JButton("Ver top 4");
                    btnTop4.addActionListener(e -> new VentanaTop4(stats).setVisible(true));

                    JButton btnMid4 = new JButton("Ver mid 4");
                    btnMid4.addActionListener(e -> new VentanaMid4(stats).setVisible(true));

                    JButton btnBottom4 = new JButton("Ver bottom 4");
                    btnBottom4.addActionListener(e -> new VentanaBottom4(stats).setVisible(true));

                    JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
                    panelBotones.add(btnTop4);
                    panelBotones.add(btnMid4);
                    panelBotones.add(btnBottom4);

                    panelGrafica.add(panelBotones, BorderLayout.SOUTH);

                    center.removeAll();
                    center.add(panelGrafica, BorderLayout.CENTER);
                    center.revalidate();
                    center.repaint();

                } catch (Exception e) {
                    center.removeAll();
                    center.add(new JLabel("Error: " + e.getMessage(), SwingConstants.CENTER), BorderLayout.CENTER);
                }
            }
        };
        worker.execute();
    }
}
/* ----------------------- Ventana Top4 ------------------------------ */
public static class VentanaTop4 extends JFrame {
    public VentanaTop4(StatsCollectorC stats) {
        setTitle("Top 4 algoritmos más eficientes"); // Título
        setSize(1000, 700);
        setLocationRelativeTo(null); // Centrada
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("Comparativa de los 4 algoritmos más rápidos", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        root.add(titulo, BorderLayout.NORTH);

        DefaultCategoryDataset datasetTop4 = new DefaultCategoryDataset();

        // Obtener top 4 por promedio
        Map<String, Double> map = new HashMap<>();
        for (String clave : stats.getAllKeys()) {
            double avg = stats.getCount(clave) > 0 ? stats.getAverage(clave) : Double.POSITIVE_INFINITY;
            map.put(clave, avg);
        }

        List<String> top4 = map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue()) // Ordena por eficiencia
                .limit(4) // Toma los 4 primeros
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // Usar mismos tamaños que la gráfica global
        int[] tamanos = {100, 1000, 10000, 50000, 100000, 200000};
        for (String algoritmo : top4) {
            for (int tamaño : tamanos) {
                double tiempo = stats.getAverageBySize(algoritmo, tamaño) * 1_000_000.0;
                datasetTop4.addValue(tiempo, algoritmo, String.valueOf(tamaño));
            }
        }

        JFreeChart chartTop4 = ChartFactory.createLineChart(
                "Top 4 algoritmos por eficiencia",
                "Tamaño",
                "Tiempo promedio (ns)",
                datasetTop4
        );

        CategoryPlot plotTop4 = chartTop4.getCategoryPlot();
        plotTop4.setRenderer(new LineAndShapeRenderer());

        ChartPanel chartPanelTop4 = new ChartPanel(chartTop4);
        root.add(chartPanelTop4, BorderLayout.CENTER);
        setContentPane(root);
    }
}
/* ----------------------- Ventana Mid4 ------------------------------ */
public static class VentanaMid4 extends JFrame {
    public VentanaMid4(StatsCollectorC stats) {
        setTitle("Mid 4 algoritmos intermedios"); // Título
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("Comparativa de los 4 algoritmos intermedios", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        root.add(titulo, BorderLayout.NORTH);

        DefaultCategoryDataset datasetMid4 = new DefaultCategoryDataset();

        // Ordenar todos los algoritmos por promedio
        Map<String, Double> map = new HashMap<>();
        for (String clave : stats.getAllKeys()) {
            double avg = stats.getCount(clave) > 0 ? stats.getAverage(clave) : Double.POSITIVE_INFINITY;
            map.put(clave, avg);
        }

        List<String> ordenados = map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // Tomar los 4 del medio
        int start = (ordenados.size() / 2) - 2;
        if (start < 0) start = 0;
        List<String> mid4 = ordenados.subList(start, Math.min(start + 4, ordenados.size()));

        int[] tamanos = {100, 1000, 10000, 50000, 100000, 200000};
        for (String algoritmo : mid4) {
            for (int tamaño : tamanos) {
                double tiempo = stats.getAverageBySize(algoritmo, tamaño) * 1_000_000.0;
                datasetMid4.addValue(tiempo, algoritmo, String.valueOf(tamaño));
            }
        }

        JFreeChart chartMid4 = ChartFactory.createLineChart(
                "Mid 4 algoritmos por eficiencia",
                "Tamaño",
                "Tiempo promedio (ns)",
                datasetMid4
        );

        CategoryPlot plotMid4 = chartMid4.getCategoryPlot();
        plotMid4.setRenderer(new LineAndShapeRenderer());

        ChartPanel chartPanelMid4 = new ChartPanel(chartMid4);
        root.add(chartPanelMid4, BorderLayout.CENTER);
        setContentPane(root);
    }
/* ----------------------- Ventana Bottom4 ------------------------------ */
public static class VentanaBottom4 extends JFrame {
    public VentanaBottom4(StatsCollectorC stats) {
        setTitle("Bottom 4 algoritmos menos eficientes"); // Título
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("Comparativa de los 4 algoritmos más lentos", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        root.add(titulo, BorderLayout.NORTH);

        DefaultCategoryDataset datasetBottom4 = new DefaultCategoryDataset();

        // Obtener bottom 4 por promedio
        Map<String, Double> map = new HashMap<>();
        for (String clave : stats.getAllKeys()) {
            double avg = stats.getCount(clave) > 0 ? stats.getAverage(clave) : Double.POSITIVE_INFINITY;
            map.put(clave, avg);
        }

        List<String> bottom4 = map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())) // Ordena de peor a mejor
                .limit(4) // Toma los 4 últimos
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        int[] tamanos = {100, 1000, 10000, 50000, 100000, 200000};
        for (String algoritmo : bottom4) {
            for (int tamaño : tamanos) {
                double tiempo = stats.getAverageBySize(algoritmo, tamaño) * 1_000_000.0;
                datasetBottom4.addValue(tiempo, algoritmo, String.valueOf(tamaño));
            }
        }

        JFreeChart chartBottom4 = ChartFactory.createLineChart(
                "Bottom 4 algoritmos por eficiencia",
                "Tamaño",
                "Tiempo promedio (ns)",
                datasetBottom4
        );

        CategoryPlot plotBottom4 = chartBottom4.getCategoryPlot();
        plotBottom4.setRenderer(new LineAndShapeRenderer());

        ChartPanel chartPanelBottom4 = new ChartPanel(chartBottom4);
        root.add(chartPanelBottom4, BorderLayout.CENTER);
        setContentPane(root);
    }
}

/* ----------------------- Comparación automática ------------------------------ */
public static StatsCollectorC runComparisonMultiSizes(int segundos, AlgorithmCollection algos) throws InterruptedException {
    int[] tamanos = {100, 1000, 10000, 50000, 100000, 200000}; // Tamaños de prueba
    StatsCollectorC stats = new StatsCollectorC();

    for (int chosenSize : tamanos) {
        int[] baseArray = DataGeneratorC.generateRandomArray(chosenSize); // Genera arreglo aleatorio
        ArrayList<Integer> baseList = DataGeneratorC.arrayToArrayList(baseArray); // Convierte a lista

        CountDownLatch startLatch = new CountDownLatch(1);
        Thread[] threads = new Thread[AlgorithmCollection.ALGO_NAMES.length * 2]; // 12 hilos (6 algoritmos × 2 variantes)
        int idx = 0;
        long endTimeMillis = System.currentTimeMillis() + segundos * 1000L;

        // Crear hilos para arrays
        for (String algoName : AlgorithmCollection.ALGO_NAMES) {
            threads[idx++] = new Thread(new SortWorkerC(algoName, true, baseArray, baseList,
                    endTimeMillis, startLatch, stats, algos));
        }
        // Crear hilos para listas
        for (String algoName : AlgorithmCollection.ALGO_NAMES) {
            threads[idx++] = new Thread(new SortWorkerC(algoName, false, baseArray, baseList,
                    endTimeMillis, startLatch, stats, algos));
        }

        for (Thread t : threads) t.start();
        Thread.sleep(50);
        startLatch.countDown();
        for (Thread t : threads) t.join();
    }

    stats.printReport(); // Imprime reporte
    stats.printRanking(); // Imprime ranking
       return null;
    }
}
}
