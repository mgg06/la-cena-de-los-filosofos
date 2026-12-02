// Prepara la mesa, arranca los hilos y muestra cuántas raciones ha terminado cada filósofo
public class CenaFilosofos {
    // Hay un palillo por sitio y cada comensal intenta terminar tres raciones
    private static final int NUMERO_FILOSOFOS = 5;
    private static final int RACIONES_POR_FILOSOFO = 3;

    // Java empieza a ejecutar el programa por este método
    public static void main(String[] args) {
        // Primero creo los cinco palillos para poder compartirlos entre los vecinos
        Palillo[] palillos = new Palillo[NUMERO_FILOSOFOS];
        for (int i = 0; i < palillos.length; i++) {
            // El array empieza en 0, pero en la consola los palillos van del 1 al 5
            palillos[i] = new Palillo(i + 1);
        }

        // Guardo cada filósofo para leer su cuenta al final y cada hilo para esperar a que termine
        Filosofo[] filosofos = new Filosofo[NUMERO_FILOSOFOS];
        Thread[] hilos = new Thread[NUMERO_FILOSOFOS];
        for (int i = 0; i < hilos.length; i++) {
            // El módulo vuelve al índice 0 al pasar del último palillo al primero
            int posicionDerecha = (i + 1) % palillos.length;
            // Paso los palillos de la mesa para que dos vecinos pidan permiso al mismo objeto
            filosofos[i] = new Filosofo(i + 1, palillos[i], palillos[posicionDerecha], RACIONES_POR_FILOSOFO);
            hilos[i] = new Thread(filosofos[i], "Filósofo " + (i + 1));
        }

        System.out.println("La cena de los filósofos");

        // start crea una ejecución independiente y cada hilo ejecuta el run de su filósofo
        // Si llamara a run directamente, los filósofos trabajarían uno detrás de otro en main
        for (Thread hilo : hilos) {
            hilo.start();
        }

        try {
            // Todos los hilos ya han arrancado y join solo hace que main espere al final
            for (Thread hilo : hilos) {
                hilo.join();
            }
        } catch (InterruptedException e) {
            // Si se interrumpe la espera principal, aviso también a los filósofos para que salgan
            for (Thread hilo : hilos) {
                hilo.interrupt();
            }
            Thread.currentThread().interrupt();
            System.out.println("La cena se ha interrumpido");
            return;
        }

        // Después de join puedo leer lo que escribió cada hilo en su propio contador
        System.out.println("Resumen de la cena");
        for (int i = 0; i < filosofos.length; i++) {
            System.out.println("Filósofo " + (i + 1) + " | Raciones terminadas "
                    + filosofos[i].getRacionesComidas() + " de " + RACIONES_POR_FILOSOFO);
        }
    }
}
