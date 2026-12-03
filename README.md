# La cena de los filósofos

Ejercicio del tema 7 de Programación de Servicios y Procesos. En la mesa hay cinco filósofos y cinco palillos. Cada filósofo necesita los palillos de sus dos lados para comer. Cuando acaba una ración, deja los palillos y vuelve a pensar.

## Cómo he montado la cena

En `CenaFilosofos` preparo la mesa y arranco los cinco hilos. Le doy a cada `Filosofo` sus dos `Palillo` y las tres raciones que tiene que terminar. Un detalle es que los vecinos reciben el mismo objeto para el palillo que comparten. Por ejemplo, el filósofo 1 y el 5 se pasan el palillo 1. Ese palillo tiene un `Semaphore(1, true)`, así que mientras uno tiene el permiso, el otro espera.

Si los cinco cogieran primero el de su izquierda, podrían quedarse todos con un palillo en la mano, esperando al vecino. Para evitarlo, cada uno pide primero el de número más bajo. Se ve con el filósofo 5. Tiene los palillos 5 y 1 a sus lados, pero pide primero el 1. Así, si alguien espera con un palillo cogido, siempre espera por uno de número mayor y la cadena no puede volver al principio.

El `true` del semáforo sirve para respetar la cola. Si un filósofo termina de comer y vuelve a pedir un palillo, otro que ya estaba esperando mantiene su turno. También he puesto un `finally` por cada palillo. Si se interrumpe al filósofo antes de conseguir el segundo, solo devuelve el primero, que es el que llegó a coger.

## Cómo lo ejecuto

En IntelliJ IDEA abro la carpeta del proyecto, selecciono un JDK 8 o posterior y ejecuto `CenaFilosofos.main()`. Si `src` aparece como carpeta normal, pulso con el botón derecho y elijo **Mark Directory as > Sources Root**.

En PowerShell, desde la carpeta del proyecto:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out src/Palillo.java src/Filosofo.java src/CenaFilosofos.java
java -cp out CenaFilosofos
```

Para comprobarlo miro quién está pensando, quién intenta comer y con qué palillos está comiendo cada uno. Los mensajes pueden salir en un orden distinto cada vez. Lo que busco al final es que los cinco hayan hecho `3 de 3`. El `join()` permite mostrar ese resumen cuando ya han acabado todos.

## Pruebas de interrupción

Después de compilar el programa, ejecuta estos comandos:

```powershell
javac -encoding UTF-8 -cp out -d out pruebas/PruebaInterrupcion.java
java -cp out PruebaInterrupcion
```

La primera prueba interrumpe a un filósofo que está esperando el segundo palillo. La segunda lo interrumpe después de que consiga los dos. En ambas se comprueba que no se cuenta una ración sin terminar y que se pueden volver a coger los palillos.
