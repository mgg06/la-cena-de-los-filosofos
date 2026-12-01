// Prepara la mesa, arranca los hilos y espera a que termine la cena
public class CenaFilosofos {
    // Hay un palillo por sitio y cada comensal intenta terminar tres raciones
    private static final int NUMERO_FILOSOFOS = 5;
    private static final int RACIONES_POR_FILOSOFO = 3;

    // Java empieza a ejecutar el programa por este método
    public static void main(String[] args) throws InterruptedException {
        // Primero creo los cinco palillos para poder compartirlos entre los vecinos
        Palillo[] palillos = new Palillo[NUMERO_FILOSOFOS];
        for (int i = 0; i < palillos.length; i++) {
            // El array empieza en 0, pero en la consola los palillos van del 1 al 5
            palillos[i] = new Palillo(i + 1);
        }

        // Guardo los hilos para poder esperar a que terminen
        Thread[] hilos = new Thread[NUMERO_FILOSOFOS];
        for (int i = 0; i < hilos.length; i++) {
            // El módulo vuelve al índice 0 al pasar del último palillo al primero
            int posicionDerecha = (i + 1) % palillos.length;
            // Paso los palillos de la mesa para que dos vecinos pidan permiso al mismo objeto
            Filosofo filosofo = new Filosofo(i + 1, palillos[i], palillos[posicionDerecha], RACIONES_POR_FILOSOFO);
            hilos[i] = new Thread(filosofo, "Filósofo " + (i + 1));
        }

        System.out.println("La cena de los filósofos");

        // start crea una ejecución independiente y cada hilo ejecuta el run de su filósofo
        // Si llamara a run directamente, los filósofos trabajarían uno detrás de otro en main
        for (Thread hilo : hilos) {
            hilo.start();
        }

        // Todos los hilos ya han arrancado y join solo hace que main espere al final
        for (Thread hilo : hilos) {
            hilo.join();
        }
    }
}
