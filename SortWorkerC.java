/* 
   La clase SortWorker representa un trabajador (hilo) que ejecuta un algoritmo de ordenamiento 
   de manera concurrente. 
   Cada instancia de SortWorker:
   - Recibe un algoritmo específico y si debe trabajar con arreglo o lista.
   - Espera a que todos los hilos estén listos mediante un CountDownLatch.
   - Ejecuta el algoritmo repetidamente hasta que se cumpla el tiempo límite.
   - Registra los tiempos de ejecución en el objeto StatsCollector.
   En resumen: permite correr múltiples algoritmos en paralelo para comparar su eficiencia.
*/

package ed_proyectofinalcomentado; // Define el paquete donde se encuentra la clase

import java.util.ArrayList; // Importa ArrayList para manejar listas dinámicas
import java.util.concurrent.CountDownLatch; // Importa CountDownLatch para sincronizar hilos

public class SortWorkerC implements Runnable { // Clase SortWorker que implementa Runnable (para usar en hilos)
    private final String algoName; // Nombre del algoritmo a ejecutar
    private final boolean isArrayVariant; // Indica si se ejecuta sobre arreglo (true) o lista (false)
    private final int[] baseArray; // Arreglo base de datos
    private final ArrayList<Integer> baseList; // Lista base de datos
    private final long endTimeMillis; // Tiempo límite de ejecución en milisegundos
    private final CountDownLatch startLatch; // Latch para sincronizar inicio de hilos
    private final StatsCollectorC stats; // Objeto para recolectar estadísticas
    private final AlgorithmCollection algos; // Colección de algoritmos disponibles

    // Constructor que inicializa todos los campos necesarios
    public SortWorkerC(String algoName, boolean isArrayVariant, int[] baseArray, ArrayList<Integer> baseList, long endTimeMillis, CountDownLatch startLatch, StatsCollectorC stats, AlgorithmCollection algos) {
        this.algoName = algoName; // Nombre del algoritmo
        this.isArrayVariant = isArrayVariant; // Variante (array o lista)
        this.baseArray = baseArray; // Arreglo base
        this.baseList = baseList; // Lista base
        this.endTimeMillis = endTimeMillis; // Tiempo límite
        this.startLatch = startLatch; // Latch de inicio
        this.stats = stats; // Objeto de estadísticas
        this.algos = algos; // Colección de algoritmos
    }

    @Override
    public void run() { // Método que ejecuta el hilo
        try {
            // Esperar hasta que todos los hilos estén listos
            startLatch.await(); // Bloquea hasta que el latch se libere
        } catch (InterruptedException e) { // Si el hilo es interrumpido
            Thread.currentThread().interrupt(); // Marca el hilo como interrumpido
            return; // Sale del método
        }

        // Ejecuta mientras no se haya alcanzado el tiempo límite
        while (System.currentTimeMillis() < endTimeMillis) {
            if (isArrayVariant) { // Si es variante de arreglo
                int[] working = DataGeneratorC.cloneArray(baseArray); // Clona el arreglo base
                long t0 = System.nanoTime(); // Tiempo inicial
                try {
                    algos.sortArrayByName(algoName, working); // Ordena el arreglo con el algoritmo
                    long t1 = System.nanoTime(); // Tiempo final
                    long millis = (t1 - t0) / 1_000_000; // Calcula tiempo en milisegundos
                    stats.record(algoName + "Array", baseArray.length, millis); // Registra resultado en estadísticas
                } catch (Exception e) { // Manejo de errores
                    System.out.println(Thread.currentThread().getName() + " -> Error en " + algoName + ": " + e.getMessage()); // Mensaje de error
                    break; // Sale del bucle
                }
            } else { // Si es variante de lista
                ArrayList<Integer> workingList = DataGeneratorC.cloneList(baseList); // Clona la lista base
                long t0 = System.nanoTime(); // Tiempo inicial
                try {
                    algos.sortListByName(algoName, workingList); // Ordena la lista con el algoritmo
                    long t1 = System.nanoTime(); // Tiempo final
                    long millis = (t1 - t0) / 1_000_000; // Calcula tiempo en milisegundos
                    stats.record(algoName + "List", baseList.size(), millis); // Registra resultado en estadísticas
                } catch (Exception e) { // Manejo de errores
                    System.out.println(Thread.currentThread().getName() + " -> Error en " + algoName + ": " + e.getMessage()); // Mensaje de error
                    break; // Sale del bucle
                }
            }

            try {
                Thread.sleep(1); // Pausa breve para evitar saturar CPU
            } catch (InterruptedException e) { // Si el hilo es interrumpido durante la pausa
                Thread.currentThread().interrupt(); // Marca el hilo como interrumpido
                break; // Sale del bucle
            }
        }
    }
}
