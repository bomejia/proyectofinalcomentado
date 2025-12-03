/* 
   La clase StatsCollector se encarga de recolectar y analizar estadísticas 
   sobre la ejecución de los algoritmos de ordenamiento. 
   Permite:
   - Registrar tiempos de ejecución por algoritmo y por tamaño de entrada.
   - Calcular métricas como promedio, mínimo, máximo y total de ejecuciones.
   - Generar reportes en consola con los resultados.
   - Mostrar un ranking de algoritmos según su eficiencia (menor promedio = más eficiente).
   Es esencial para comparar el rendimiento de los algoritmos en pruebas concurrentes.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

import java.util.ArrayList; // Importa ArrayList para listas dinámicas
import java.util.Collections; // Importa utilidades para ordenar colecciones
import java.util.HashSet;   // Importa HashSet para conjuntos sin duplicados
import java.util.List;      // Importa List para listas genéricas
import java.util.Map;       // Importa Map para mapas clave-valor
import java.util.HashMap;   // Importa HashMap para mapas no concurrentes
import java.util.Set;       // Importa Set para conjuntos
import java.util.concurrent.ConcurrentHashMap; // Importa ConcurrentHashMap para mapas seguros en concurrencia
import java.util.concurrent.atomic.AtomicInteger; // Importa AtomicInteger para contadores seguros en concurrencia
import java.util.stream.Collectors; // Importa Collectors para operaciones con streams

public class StatsCollectorC { // Clase pública StatsCollector
    private final ConcurrentHashMap<String, AtomicInteger> counts = new ConcurrentHashMap<>(); // Número de ejecuciones por algoritmo
    private final ConcurrentHashMap<String, Long> totalTimes = new ConcurrentHashMap<>(); // Tiempo total acumulado por algoritmo
    private final ConcurrentHashMap<String, Long> minTimes = new ConcurrentHashMap<>(); // Tiempo mínimo registrado por algoritmo
    private final ConcurrentHashMap<String, Long> maxTimes = new ConcurrentHashMap<>(); // Tiempo máximo registrado por algoritmo
    private int chosenSize; // Tamaño de entrada elegido para la prueba

    // Tiempos por algoritmo y tamaño
    private final ConcurrentHashMap<String, ConcurrentHashMap<Integer, List<Long>>> timesBySize = new ConcurrentHashMap<>(); // Guarda tiempos por algoritmo y tamaño de entrada

    // Registrar ejecución global (sin tamaño específico)
    public void record(String key, long millis) {
        counts.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet(); // Incrementa contador de ejecuciones
        totalTimes.merge(key, millis, Long::sum); // Suma tiempo total
        minTimes.merge(key, millis, (oldVal, newVal) -> Math.min(oldVal, newVal)); // Actualiza mínimo
        maxTimes.merge(key, millis, (oldVal, newVal) -> Math.max(oldVal, newVal)); // Actualiza máximo
    }

    // Registrar ejecución con tamaño específico
    public void record(String key, int size, long millis) {
        record(key, millis); // Registra ejecución global
        timesBySize
            .computeIfAbsent(key, k -> new ConcurrentHashMap<>()) // Crea mapa interno si no existe
            .computeIfAbsent(size, s -> new ArrayList<>()) // Crea lista de tiempos para ese tamaño si no existe
            .add(millis); // Agrega tiempo a la lista
    }

    // Getters de métricas
    public int getCount(String key) {
        AtomicInteger v = counts.get(key); // Obtiene contador
        return v == null ? 0 : v.get(); // Devuelve valor o 0 si no existe
    }

    public long getTotalTime(String key) {
        return totalTimes.getOrDefault(key, 0L); // Devuelve tiempo total o 0 si no existe
    }

    public double getAverage(String key) {
        int c = getCount(key); // Obtiene número de ejecuciones
        if (c == 0) return Double.NaN; // Si no hay ejecuciones, devuelve NaN
        return (double) getTotalTime(key) / c; // Calcula promedio
    }

    public long getMin(String key) {
        return minTimes.getOrDefault(key, 0L); // Devuelve mínimo o 0 si no existe
    }

    public long getMax(String key) {
        return maxTimes.getOrDefault(key, 0L); // Devuelve máximo o 0 si no existe
    }

    public double getAverageBySize(String key, int size) {
        List<Long> lista = timesBySize
                .getOrDefault(key, new ConcurrentHashMap<>()) // Obtiene mapa interno
                .getOrDefault(size, new ArrayList<>()); // Obtiene lista de tiempos para ese tamaño
        if (lista.isEmpty()) return Double.NaN; // Si no hay datos, devuelve NaN
        return lista.stream().mapToLong(Long::longValue).average().orElse(Double.NaN); // Calcula promedio con streams
    }

    public Set<Integer> getSizesForKey(String key) {
        return timesBySize.getOrDefault(key, new ConcurrentHashMap<>()).keySet(); // Devuelve todos los tamaños registrados para un algoritmo
    }

    public Set<String> getAllKeys() {
        Set<String> todas = new HashSet<>(counts.keySet()); // Conjunto de claves de counts
        todas.addAll(totalTimes.keySet()); // Agrega claves de totalTimes
        todas.addAll(timesBySize.keySet()); // Agrega claves de timesBySize
        return todas; // Devuelve conjunto completo de claves
    }

    public void setChosenSize(int size) {
        this.chosenSize = size; // Guarda tamaño elegido
    }

    public int getChosenSize() {
        return chosenSize; // Devuelve tamaño elegido
    }

    // Reporte en consola (desacoplado de AlgorithmCollection)
    public void printReport() {
        System.out.println("\n--- Reporte por función ---"); // Encabezado del reporte

        // Derivar nombres base (sin sufijo Array/List) a partir de claves registradas
        Set<String> baseNames = getAllKeys().stream()
                .map(k -> k.endsWith("Array") ? k.substring(0, k.length() - "Array".length())
                        : k.endsWith("List") ? k.substring(0, k.length() - "List".length()) : k)
                .collect(Collectors.toCollection(HashSet::new)); // Obtiene nombres base

        List<String> orden = new ArrayList<>(baseNames); // Convierte a lista
        Collections.sort(orden); // Ordena alfabéticamente

        for (String base : orden) { // Recorre cada algoritmo base
            String kArr = base + "Array"; // Clave para versión arreglo
            String kList = base + "List"; // Clave para versión lista

            if (counts.containsKey(kArr) || totalTimes.containsKey(kArr)) { // Si hay datos para arreglo
                System.out.printf("%s - Count: %d, Total ms: %d, Promedio ms: %.3f, Min: %d, Max: %d%n",
                        kArr, getCount(kArr), getTotalTime(kArr), getAverage(kArr), getMin(kArr), getMax(kArr)); // Imprime métricas
            }
            if (counts.containsKey(kList) || totalTimes.containsKey(kList)) { // Si hay datos para lista
                System.out.printf("%s - Count: %d, Total ms: %d, Promedio ms: %.3f, Min: %d, Max: %d%n%n",
                        kList, getCount(kList), getTotalTime(kList), getAverage(kList), getMin(kList), getMax(kList)); // Imprime métricas
            }
        }
    }

        // Ranking por promedio (menor = más eficiente)
    public void printRanking() {
        System.out.println("\n--- Ranking por promedio (menor = más eficiente) ---"); // Encabezado del ranking
        Map<String, Double> map = new HashMap<>(); // Mapa para guardar promedios
        for (String key : getAllKeys()) { // Recorre todas las claves registradas
            double avg = getCount(key) > 0 ? getAverage(key) : Double.POSITIVE_INFINITY; // Calcula promedio o infinito si no hay datos
            map.put(key, avg); // Guarda en mapa
        }

        // Ordena los algoritmos por promedio de tiempo (menor primero)
        List<Map.Entry<String, Double>> ordenados = map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue()) // Ordena por valor (promedio)
                .collect(Collectors.toList()); // Convierte a lista

        int rank = 1; // Contador de ranking
        for (Map.Entry<String, Double> entry : ordenados) { // Recorre lista ordenada
            String clave = entry.getKey(); // Nombre del algoritmo (ej. BubbleArray, QuickList)
            double valor = entry.getValue(); // Promedio de tiempo
            String avgStr = (valor == Double.POSITIVE_INFINITY) ? "N/A" : String.format("%.3f ms", valor); // Formatea promedio
            System.out.printf("%2d. %s --> %s%n", rank++, clave, avgStr); // Imprime ranking con posición, nombre y promedio
        }
    }
}
