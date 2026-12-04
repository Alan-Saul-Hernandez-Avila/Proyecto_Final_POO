# Simulador de Sistema Bancario y Créditos (Java)

Proyecto final de POO. Aplicación de escritorio (Swing) con diseño de banca tradicional: login por rol,
cuenta con depósitos, retiros y transferencias, caja de ahorro, préstamos con tabla de amortización
(sistema francés), panel de gerente y panel de administrador. Los datos se guardan en archivos `.csv`.

## Integrantes
- (nombre 1)
- (nombre 2)
- (nombre 3)

## Estructura (dos proyectos de NetBeans)
```
MotorAmortizacion/     Librería propia (proyecto independiente; genera dist/MotorAmortizacion.jar)
  src/amortizacion/      MotorAmortizacion y CuotaAmortizacion
BancoApp/              Aplicación (genera dist/BancoApp.jar, ejecutable)
  src/banco/modelo/      Clases del negocio (Usuario, Cliente, Cuenta, Prestamo...)
  src/banco/datos/       BancoContext (Singleton) y RepositorioCsv
  src/banco/controlador/ Controladores (la lógica)
  src/banco/vista/       Ventanas (solo muestran y notifican)
  src/banco/Main.java    Punto de entrada
  data/                  Archivos .csv de prueba
docs/uml/diagramas.puml  Diagramas UML (clases, paquetes y secuencia)
```

## Cómo abrirlo y ejecutarlo en NetBeans (cualquier versión, incluida la 25)
1. *File > Open Project* y abrir las dos carpetas: **MotorAmortizacion** y **BancoApp**.
2. Clic derecho en **MotorAmortizacion** > *Clean and Build* (crea `dist/MotorAmortizacion.jar`).
3. Clic derecho en **BancoApp** > *Clean and Build* y después *Run* (F6). La clase principal es `banco.Main`.

Si NetBeans muestra "Reference Problems" en BancoApp: clic derecho > *Resolve Reference Problems* y elegir
la carpeta `MotorAmortizacion`.

Requiere JDK 11 o superior.

## Ejecutarlo sin NetBeans (solo JDK)
- Linux / macOS: `./compilar.sh` y luego `./ejecutar.sh`
- Windows: `compilar.bat` y luego `ejecutar.bat`
- O directamente: `java -jar BancoApp/dist/BancoApp.jar` (el programa busca la carpeta `data` en
  `BancoApp/` o junto a la carpeta `dist`).

## Usuarios de prueba
| Usuario | Contraseña | Rol |
|---------|-----------|-----|
| ana | 1234 | Cliente (tiene $1,000 en caja de ahorro) |
| luis | 1234 | Cliente (tiene un préstamo con 3 cuotas pagadas) |
| maria | 1234 | Cliente |
| gerente | admin | Gerente |
| admin | admin | Administrador |

## Qué hace cada rol
- **Cualquier persona (sin iniciar sesión):** puede crear su propia cuenta con el botón *"¿No tienes cuenta? Crear cuenta"*
  del login (nombre, usuario y contraseña repetida). Se crea siempre como Cliente con saldo $0 y entra directo a su panel.
  No hace falta ser administrador.
- **Cliente:** ve su saldo, caja de ahorro, deuda y movimientos; deposita, retira (sin sobregiros), transfiere
  a otro cliente, pasa dinero a su caja de ahorro y de vuelta, y pide préstamos (simula la tabla y la acepta).
- **Gerente:** ve los préstamos de todos y su tabla de amortización, registra pagos de cuotas, crea clientes con saldo inicial
  y paga los intereses mensuales de las cajas de ahorro.
- **Administrador:** ve un resumen de los usuarios (sin contraseñas), crea clientes y paga los intereses de ahorro.

## Guardado de datos
Con el botón "Guardar datos", al cerrar sesión, al aceptar un préstamo, al crear clientes y automáticamente
al cerrar la ventana. Si no existen los `.csv`, el programa inicia vacío sin errores.

## Patrones usados
- **MVC:** las ventanas solo notifican al controlador; el controlador usa el modelo.
- **Singleton:** `BancoContext` guarda todo en memoria.
- **Librería independiente:** `MotorAmortizacion` no usa nada gráfico ni conoce al Cliente.

## Sistema francés
Cuota fija cada mes. El interés se calcula sobre el saldo que falta pagar, así que al inicio la cuota es
casi todo interés y al final casi todo capital.

## Archivos CSV (carpeta `BancoApp/data`)
`clientes.csv` (id,usuario,password,nombre,rol), `cuentas.csv` (idCliente,saldo,ahorro),
`transacciones.csv` (idCliente,tipo,monto,fecha), `prestamos.csv` (id,idCliente,monto,plazo,tasa,cuotasPagadas,estado).
Los textos no deben llevar comas.

## Pruebas
`BancoApp/test/banco/PruebaSistema.java` y `MotorAmortizacion/test/amortizacion/PruebaMotor.java` son pruebas
por consola (ejecutar su `main`). Ejecutar `PruebaSistema` desde una copia de `BancoApp`, porque guarda los CSV.
