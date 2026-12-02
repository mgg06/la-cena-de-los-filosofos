import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

// Comprueba que interrumpir a un filósofo no deja permisos perdidos ni crea permisos de más
public class PruebaInterrupcion {
    private static final int LIMITE_MS = 3000;

    public static void main(String[] args) throws InterruptedException {
        probarInterrupcionAlEsperar();
        probarInterrupcionAlComer();
        System.out.println("Las pruebas de interrupción han pasado");
    }

    // Ocupo el segundo palillo antes de arrancar para forzar la espera
    private static void probarInterrupcionAlEsperar() throws InterruptedException {
        PalilloObservable primero = new PalilloObservable(1, false);
        Palillo segundo = new Palillo(2);
        segundo.coger();

        Filosofo filosofo = new Filosofo(1, primero, segundo, 1);
        Thread hilo = arrancar(filosofo);
        try {
            esperarAdquisicion(primero);
            interrumpirYComprobar(hilo, filosofo);
            comprobarQueSePuedeCoger(primero);
            comprobarQueSigueOcupado(segundo);
        } finally {
            segundo.soltar();
            hilo.interrupt();
        }
        comprobarQueSePuedeCoger(segundo);
    }

    // Espero a que los dos permisos estén cogidos y después interrumpo al filósofo
    private static void probarInterrupcionAlComer() throws InterruptedException {
        Palillo primero = new Palillo(1);
        PalilloObservable segundo = new PalilloObservable(2, true);
        Filosofo filosofo = new Filosofo(1, primero, segundo, 1);
        Thread hilo = arrancar(filosofo);
        try {
            esperarAdquisicion(segundo);
            // La barrera deja interrumpir al hilo con los dos permisos ya cogidos
            hilo.interrupt();
            segundo.dejarContinuar();
            comprobarSalida(hilo, filosofo);
            comprobarQueSePuedeCoger(primero);
            comprobarQueSePuedeCoger(segundo);
        } finally {
            hilo.interrupt();
            segundo.dejarContinuar();
        }
    }

    private static Thread arrancar(Runnable tarea) {
        Thread hilo = new Thread(tarea);
        // Si hay un fallo que deja un hilo esperando, la prueba puede cerrar la JVM
        hilo.setDaemon(true);
        hilo.start();
        return hilo;
    }

    private static void esperarAdquisicion(PalilloObservable palillo) throws InterruptedException {
        if (!palillo.cogido.await(LIMITE_MS, TimeUnit.MILLISECONDS)) {
            throw new AssertionError("El filósofo no llegó a coger el palillo " + palillo.getNumero());
        }
    }

    private static void interrumpirYComprobar(Thread hilo, Filosofo filosofo) throws InterruptedException {
        hilo.interrupt();
        comprobarSalida(hilo, filosofo);
    }

    private static void comprobarSalida(Thread hilo, Filosofo filosofo) throws InterruptedException {
        hilo.join(LIMITE_MS);
        if (hilo.isAlive() || filosofo.getRacionesComidas() != 0) {
            throw new AssertionError("El filósofo debía salir sin contabilizar la ración");
        }
    }

    private static void comprobarQueSePuedeCoger(Palillo palillo) throws InterruptedException {
        comprobarAcceso(palillo, true);
    }

    private static void comprobarQueSigueOcupado(Palillo palillo) throws InterruptedException {
        comprobarAcceso(palillo, false);
    }

    // Arranco un hilo aparte para poder poner un límite al intento de adquirir el permiso
    private static void comprobarAcceso(Palillo palillo, boolean debeEstarLibre) throws InterruptedException {
        CountDownLatch intentoIniciado = new CountDownLatch(1);
        CountDownLatch permisoCogido = new CountDownLatch(1);
        Thread hilo = arrancar(() -> {
            try {
                intentoIniciado.countDown();
                palillo.coger();
                try {
                    permisoCogido.countDown();
                } finally {
                    palillo.soltar();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        try {
            if (!intentoIniciado.await(LIMITE_MS, TimeUnit.MILLISECONDS)) {
                throw new AssertionError("No se inició la comprobación del permiso");
            }
            int tiempoEspera = debeEstarLibre ? LIMITE_MS : 150;
            if (permisoCogido.await(tiempoEspera, TimeUnit.MILLISECONDS) != debeEstarLibre) {
                throw new AssertionError("Permiso incorrecto para el palillo " + palillo.getNumero());
            }
        } finally {
            hilo.interrupt();
            hilo.join(LIMITE_MS);
        }
    }

    // CountDownLatch deja que el hilo de pruebas espere hasta que se haya adquirido el permiso
    private static class PalilloObservable extends Palillo {
        private final CountDownLatch cogido = new CountDownLatch(1);
        private final Semaphore paso;

        PalilloObservable(int numero, boolean hacerEspera) {
            super(numero);
            paso = new Semaphore(hacerEspera ? 0 : 1);
        }

        @Override
        public void coger() throws InterruptedException {
            super.coger();
            cogido.countDown();
            // La primera adquisición del segundo palillo se pausa hasta que la prueba lo indique
            paso.acquireUninterruptibly();
            paso.release();
        }

        void dejarContinuar() {
            paso.release();
        }
    }
}
