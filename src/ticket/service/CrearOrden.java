package ticket.service;

import common.util.Pantalla;
import common.util.Tabla;
import common.Sesion;
import common.enums.Categoria;
import common.util.Entrada;
import negocio.repository.MesaRepository;
import producto.domain.Producto;
import producto.repository.ProductoRepository;
import ticket.domain.Ticket;
import ticket.menu.TicketItem;
import ticket.repository.TicketRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class CrearOrden {

    private static final int MAXIMO_PENDIENTES_POR_MESA = 2;
    private static final int MAXIMO_CANTIDAD = 99;
    private static final int ID_MAXIMO = 999_999_999;

    private final MesaRepository mesaRepository;
    private final ProductoRepository productoRepository;
    private final TicketRepository ticketRepository;

    private boolean ordenCreada;

    public CrearOrden(MesaRepository mesaRepository, ProductoRepository productoRepository,
                      TicketRepository ticketRepository) {
        this.mesaRepository = mesaRepository;
        this.productoRepository = productoRepository;
        this.ticketRepository = ticketRepository;
    }


    public void crear(Scanner sc, Sesion sesion) {

        int negocioId = sesion.getNegocioId();

        Pantalla.limpiar();
        System.out.println("=== Crear orden ===\n");
        System.out.println("Ingrese 0 en cualquier campo para cancelar y volver.\n");

        if (productoRepository.getProductos(negocioId).stream().allMatch(Producto::isAgotado)) {
            System.out.println("Error: no hay productos disponibles para armar una orden.");
            return;
        }

        int mesaNumero = pedirMesa(sc, negocioId);

        if (mesaNumero == 0) {
            System.out.println("Creacion cancelada.");
            return;
        }


        Map<Producto, Integer> pedido = new LinkedHashMap<>();

        ordenCreada = false;


        String aviso = null;

        while (true) {

            mostrarPedido(mesaNumero, pedido, aviso);
            aviso = null;

            System.out.println("1. Agregar producto");
            System.out.println("2. Quitar producto");
            System.out.println("3. Confirmar orden");
            System.out.println("0. Cancelar orden\n");

            int op = Entrada.entero(sc, "Elija su opcion: ", 0, 3);

            switch (op) {

                case 1 -> aviso = agregar(sc, negocioId, pedido);
                case 2 -> aviso = quitar(sc, pedido);

                case 3 -> {

                    aviso = confirmar(sc, sesion, mesaNumero, pedido);

                    if (ordenCreada) {
                        return;
                    }

                }

                case 0 -> {

                    if (pedido.isEmpty() || Entrada.confirmar(sc, "Deseas descartar esta orden?")) {
                        System.out.println("Creacion cancelada.");
                        return;
                    }

                }

            }

        }

    }


    private int pedirMesa (Scanner sc, int negocioId) {

        while (true) {

            int numero = Entrada.entero(sc, "Numero de la mesa (0 para volver): ", 0, 50);

            if (numero == 0) {
                return 0;
            }

            if (mesaRepository.getMesaPorNumero(negocioId, numero).isEmpty()) {
                System.out.println("Error: la mesa " + numero + " no existe.");
                continue;
            }

            if (ticketRepository.contarPendientes(negocioId, numero) >= MAXIMO_PENDIENTES_POR_MESA) {
                System.out.println("Error: la mesa " + numero + " ya tiene " + MAXIMO_PENDIENTES_POR_MESA
                        + " ordenes pendientes. Sirva o cancele alguna antes de crear otra.");
                continue;
            }

            return numero;

        }

    }


    private void mostrarPedido (int mesaNumero, Map<Producto, Integer> pedido, String aviso) {

        Pantalla.limpiar();
        System.out.println("--- Orden de la mesa " + mesaNumero + " ---\n");

        if (aviso != null) {
            System.out.println(aviso + "\n");
        }

        if (pedido.isEmpty()) {
            System.out.println("(todavia no hay productos)\n");
            return;
        }

        List<String[]> filas = new ArrayList<>();
        int n = 1;

        for (Map.Entry<Producto, Integer> linea : pedido.entrySet()) {

            Producto p = linea.getKey();
            int cantidad = linea.getValue();

            filas.add(new String[] {
                    String.valueOf(n),
                    String.valueOf(cantidad),
                    p.getTitulo(),
                    "$" + p.getPrecio().toPlainString(),
                    "$" + p.getPrecio().multiply(BigDecimal.valueOf(cantidad)).toPlainString()
            });

            n++;

        }

        Tabla.imprimir(
                new String[] {"Linea", "Cant.", "Producto", "Precio unitario", "Subtotal"},
                filas,
                new int[] {5, 5, 30, 15, 12},
                new boolean[] {true, true, false, true, true});

        System.out.println("\nTotal: $" + total(pedido).toPlainString() + "\n");

    }


    private String agregar (Scanner sc, int negocioId, Map<Producto, Integer> pedido) {

        List<Producto> disponibles = new ArrayList<>();

        for (Producto p : productoRepository.getProductos(negocioId)) {

            if (!p.isAgotado()) {
                disponibles.add(p);
            }

        }

        if (disponibles.isEmpty()) {
            return "Error: no hay productos disponibles.";
        }

        Pantalla.limpiar();
        System.out.println("--- Productos disponibles ---\n");

        boolean primero = true;

        for (Categoria categoria : Categoria.values()) {

            List<String[]> filas = new ArrayList<>();

            for (Producto p : disponibles) {

                if (p.getCategoria() == categoria) {
                    filas.add(new String[] {String.valueOf(p.getId()), p.getTitulo(), "$" + p.getPrecio().toPlainString()});
                }

            }

            if (filas.isEmpty()) {
                continue;
            }

            if (!primero) {
                System.out.println();
            }

            primero = false;

            System.out.println(categoria + ":");

            Tabla.imprimir(
                    new String[] {"ID", "Titulo", "Precio unitario"},
                    filas,
                    new int[] {6, 30, 15},
                    new boolean[] {true, false, true});

        }

        System.out.println();

        while (true) {

            int id = Entrada.entero(sc, "Id del producto (0 para volver): ", 0, ID_MAXIMO);

            if (id == 0) {
                return null;
            }

            Producto elegido = null;

            for (Producto p : disponibles) {

                if (p.getId() == id) {
                    elegido = p;
                }

            }

            if (elegido == null) {
                System.out.println("Error: el producto no existe o esta agotado.");
                continue;
            }

            int enPedido = cantidadDe(pedido, elegido);
            int maximo = MAXIMO_CANTIDAD - enPedido;

            if (maximo <= 0) {
                return "Error: ya agrego el maximo (" + MAXIMO_CANTIDAD + ") de este producto.";
            }

            int cantidad = Entrada.entero(sc, "Cantidad (0 para volver): ", 0, maximo);

            if (cantidad == 0) {
                return null;
            }

            sumar(pedido, elegido, enPedido + cantidad);
            return null;

        }

    }


    private String quitar (Scanner sc, Map<Producto, Integer> pedido) {

        if (pedido.isEmpty()) {
            return "Error: la orden no tiene productos.";
        }

        int numero = Entrada.entero(sc, "Numero de la linea a quitar (0 para volver): ", 0, pedido.size());

        if (numero == 0) {
            return null;
        }

        Producto aQuitar = new ArrayList<>(pedido.keySet()).get(numero - 1);
        pedido.remove(aQuitar);

        return "Producto quitado.";

    }


    private String confirmar (Scanner sc, Sesion sesion, int mesaNumero, Map<Producto, Integer> pedido) {

        if (pedido.isEmpty()) {
            return "Error: agregue al menos un producto.";
        }


        List<Producto> invalidos = new ArrayList<>();

        for (Producto p : pedido.keySet()) {

            Optional<Producto> actual = productoRepository.getProducto(sesion.getNegocioId(), p.getId());

            if (actual.isEmpty() || actual.get().isAgotado()) {
                invalidos.add(p);
            }

        }

        if (!invalidos.isEmpty()) {

            StringBuilder aviso = new StringBuilder();

            for (Producto p : invalidos) {

                pedido.remove(p);

                if (!aviso.isEmpty()) {
                    aviso.append("\n");
                }

                aviso.append("Aviso: '").append(p.getTitulo()).append("' ya no esta disponible y se quito de la orden.");

            }

            return aviso.toString();

        }


        if (ticketRepository.contarPendientes(sesion.getNegocioId(), mesaNumero) >= MAXIMO_PENDIENTES_POR_MESA) {
            return "Error: la mesa " + mesaNumero + " ya tiene " + MAXIMO_PENDIENTES_POR_MESA
                    + " ordenes pendientes. No se pudo crear la orden.";
        }

        if (!Entrada.confirmar(sc, "Confirmar la orden por $" + total(pedido).toPlainString() + "?")) {
            return "La orden sigue sin enviarse. Puede seguir editandola.";
        }

        List<TicketItem> items = new ArrayList<>();

        for (Map.Entry<Producto, Integer> linea : pedido.entrySet()) {

            Producto p = linea.getKey();
            items.add(new TicketItem(sesion.getNegocioId(), p.getTitulo(), p.getPrecio(), linea.getValue()));

        }

        Ticket ticket = new Ticket(sesion.getNegocioId(), 0, mesaNumero,
                sesion.getUsuarioId(), sesion.getAlias(), total(pedido));

        ticketRepository.createTicket(ticket, items);

        System.out.println("\nOrden #" + ticket.getNumero() + " creada para la mesa " + mesaNumero
                + ". Quedo en espera de cocina.");

        ordenCreada = true;

        return null;

    }


    private BigDecimal total (Map<Producto, Integer> pedido) {

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Producto, Integer> linea : pedido.entrySet()) {
            total = total.add(linea.getKey().getPrecio().multiply(BigDecimal.valueOf(linea.getValue())));
        }

        return total;

    }


    private int cantidadDe (Map<Producto, Integer> pedido, Producto producto) {

        for (Map.Entry<Producto, Integer> linea : pedido.entrySet()) {

            if (linea.getKey().getId() == producto.getId()) {
                return linea.getValue();
            }

        }

        return 0;

    }


    private void sumar (Map<Producto, Integer> pedido, Producto producto, int cantidadTotal) {

        for (Producto existente : pedido.keySet()) {

            if (existente.getId() == producto.getId()) {
                pedido.put(existente, cantidadTotal);
                return;
            }

        }

        pedido.put(producto, cantidadTotal);

    }

}
