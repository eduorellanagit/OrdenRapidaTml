package producto.service;

import common.util.Pantalla;
import common.util.Entrada;
import producto.domain.Producto;
import producto.repository.ProductoRepository;

import java.util.Optional;
import java.util.Scanner;

public class EditarProductoEstado {

    private static final int ID_MAXIMO = 999_999_999;

    private final ProductoRepository productoRepository;

    public EditarProductoEstado(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }


    public void cambiarEstado (Scanner sc, int negocioId) {

        Pantalla.limpiar();
        System.out.println("=== Cambiar Estado del Producto ===\n");

        if (!ListaProductos.mostrar(productoRepository, negocioId)) {
            return;
        }

        elegirYCambiar(sc, negocioId);

    }


    public void elegirYCambiar (Scanner sc, int negocioId) {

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

            Producto p = producto.get();


            boolean nuevoAgotado = !p.isAgotado();

            String pregunta = nuevoAgotado
                    ? "Cambiar estado de '" + p.getTitulo() + "' a 'Agotado'?"
                    : "Cambiar estado de '" + p.getTitulo() + "' a 'Disponible'?";

            if (Entrada.confirmar(sc, pregunta)) {

                p.cambiarProductoEstado(nuevoAgotado);
                productoRepository.update(p);

                System.out.println("Producto Actualizado Correctamente.");

            } else {
                System.out.println("Operacion cancelada.");
            }

            return;

        }

    }

}
