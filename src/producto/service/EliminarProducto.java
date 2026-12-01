package producto.service;

import common.util.Pantalla;
import common.util.Entrada;
import producto.domain.Producto;
import producto.repository.ProductoRepository;

import java.util.Optional;
import java.util.Scanner;

public class EliminarProducto {

    private static final int ID_MAXIMO = 999_999_999;

    private final ProductoRepository productoRepository;

    public EliminarProducto (ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }


    public void eliminarProducto (Scanner sc, int negocioId) {

        Pantalla.limpiar();
        System.out.println("=== Eliminar Producto ===\n");

        if (!ListaProductos.mostrar(productoRepository, negocioId)) {
            return;
        }

        while (true) {

            int productoId = Entrada.entero(sc, "Ingrese el id del producto (0 para volver): ", 0, ID_MAXIMO);

            if (productoId == 0) {
                return;
            }

            Optional<Producto> producto = productoRepository.getProducto(negocioId, productoId);

            if (producto.isEmpty()) {
                System.out.println("Error: Producto no encontrado.");
                continue;
            }

            if (Entrada.confirmar(sc, "Deseas eliminar el producto '" + producto.get().getTitulo() + "'?")) {
                productoRepository.delete(producto.get());
                System.out.println("Producto Eliminado Correctamente.");
            } else {
                System.out.println("Operacion cancelada.");
            }

            return;

        }

    }

}
