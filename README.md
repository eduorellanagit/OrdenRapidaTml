# OrdenRapida

**Versión para terminal (consola).** Sistema de gestión de pedidos para restaurantes y cafeterías, desarrollado en Java 21. No tiene interfaz gráfica: todo se maneja escribiendo en la consola el número de la opción elegida.

## Descripción

OrdenRapida organiza el recorrido de un pedido entre las tres personas que intervienen en un local:

- **Administrador:** crea el negocio y configura todo (productos, mesas y cuentas de empleados) y consulta el historial.
- **Mesero:** toma el pedido de una mesa, sigue su estado y recibe avisos si cocina cancela una orden.
- **Cocina:** ve las órdenes nuevas, las acepta, las termina o las cancela (con motivo) y marca los platos agotados.

Cada negocio tiene sus propios datos, separados de los de los demás. La información se guarda en una base de datos H2 dentro de la carpeta del proyecto, por lo que **no necesita conexión a internet** ni instalar un motor de base de datos.

## Funciones

**Administrador**
- Productos: crear, editar, eliminar, ver por categoría (Comida, Bebida, Postre) y marcar agotado o disponible.
- Mesas: crear, eliminar y ver (hasta 50).
- Cuentas: crear, activar o desactivar, cambiar la contraseña y eliminar la cuenta de mesero y la de cocina.
- Historial: órdenes completadas y canceladas, filtradas por año y mes, con detalle de cada una.
- Negocio: eliminar el negocio con todos sus datos.

**Mesero**
- Crear órdenes, viendo el pedido en curso y el total.
- Ver las órdenes en espera (puede cancelarlas), en preparación y terminadas (las marca como entregadas).
- Ver los avisos de las órdenes que cocina canceló, con el motivo.

**Cocina**
- Órdenes nuevas: aceptar o cancelar.
- Órdenes en proceso: terminar o cancelar.
- Platos agotados.

Ciclo de una orden: `ESPERA -> PREPARANDO -> TERMINADO -> ENTREGADO`, o `CANCELADO` (por el mesero sin motivo, o por cocina con motivo obligatorio).

Reglas: máximo 2 órdenes pendientes por mesa, de 1 a 99 unidades por producto y contraseñas guardadas como hash con sal (nunca en texto plano).

## Requisitos

- **Java 21 o superior** (JDK). Se comprueba con `java -version`.
- La base de datos H2 ya está incluida en `lib/h2-2.5.252.jar`: no hace falta descargar nada más.

## Cómo ejecutarlo

### Con un IDE (IntelliJ IDEA o NetBeans)
1. Abrir o importar la carpeta del proyecto.
2. Agregar `lib/h2-2.5.252.jar` como librería (Add JAR / Libraries).
3. Verificar que el nivel de Java del proyecto sea 21.
4. Ejecutar la clase `Main` (está en `src/Main.java`).

La base de datos se guarda en la carpeta `data/` del proyecto, por lo que el programa debe ejecutarse desde la carpeta del proyecto (los IDE lo hacen por defecto).

### Desde la terminal
En la carpeta del proyecto:

```bash
# Linux / macOS
mkdir -p out
javac -encoding UTF-8 -cp lib/h2-2.5.252.jar -d out $(find src -name '*.java')
java -cp "out:lib/h2-2.5.252.jar" Main
```

```bat
:: Windows (CMD)
dir /s /b src\*.java > fuentes.txt
mkdir out
javac -encoding UTF-8 -cp lib\h2-2.5.252.jar -d out @fuentes.txt
java -cp "out;lib\h2-2.5.252.jar" Main
```

Si se ven caracteres raros (por ejemplo en la "ñ"), ejecutar con `-Dfile.encoding=UTF-8` o configurar la consola en UTF-8.

## Datos de prueba

La carpeta `data/` incluye una base con datos de ejemplo del negocio **Cafe Central** (el nombre no distingue mayúsculas de minúsculas).

| Rol | Alias | Contraseña |
|---|---|---|
| Administrador | `admin` | `Admin1234` |
| Mesero | `mozo1` | `Mozo1234` |
| Cocina | `cocina1` | `Cocina1234` |

Para empezar desde cero se borra la carpeta `data/`: se vuelve a crear vacía al iniciar el programa y se puede registrar un negocio nuevo con **Crear cuenta**.

## Estructura

```
OrdenRapida/
    lib/        librería de la base de datos H2
    data/       archivo de la base de datos
    src/
        Main.java
        common/     conexión, esquema, enums y utilidades (entrada, validación, tablas, contraseñas)
        menu/       menús principales (inicio, administrador, mesero y cocina)
        negocio/    negocios y mesas
        producto/   productos
        usuario/    cuentas e inicio de sesión
        ticket/     órdenes e historial
```

Cada módulo (`negocio`, `producto`, `usuario` y `ticket`) tiene cuatro subcarpetas: `domain` (clases del modelo), `menu` (submenús), `repository` (acceso a la base de datos con JDBC) y `service` (acciones del usuario).

Arquitectura por capas: **menú -> servicio -> repositorio -> base de datos H2**.

## Notas

- En una terminal real la pantalla se limpia al cambiar de menú; en la consola de algunos IDE se separa con unas líneas en blanco.
- En cualquier campo, ingresar `0` cancela la operación y vuelve al menú anterior.
