package producto.service;

import common.util.Pantalla;
import common.enums.Categoria;
import common.util.Entrada;
import common.util.Validador;
import producto.domain.Producto;
import producto.repository.ProductoRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Scanner;

public class EditarProducto {

    private static final int ID_MAXIMO = 999_999_999;

    private final ProductoRepository productoRepository;

    public EditarProducto(ProductoRepository productoRepository){
        this.productoRepository = productoRepository;
    }


    public void editarProducto (Scanner sc, int negocioId) {

        Pantalla.limpiar();
        System.out.println("=== Editar Producto ===\n");
        System.out.println("Ingrese 0 en cualquier campo para cancelar y volver.\n");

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

            String titulo = Entrada.textoOCero(sc, "Titulo: ",
                    "el titulo debe tener de 2 a 30 caracteres.",
                    2, 30, true, true, true, true, true, true);

            if (titulo == null) {
                System.out.println("Edicion cancelada.");
                return;
            }

            String descripcion = Entrada.textoOCero(sc, "Descripcion: ",
                    "la descripcion es obligatoria y debe tener de 3 a 50 caracteres.",
                    3, 50, true, true, true, true, true, true);

            if (descripcion == null) {
                System.out.println("Edicion cancelada.");
                return;
            }

            BigDecimal precio = Entrada.precioOCero(sc, "Precio: ", Validador.PRECIO_MAXIMO);

            if (precio == null) {
                System.out.println("Edicion cancelada.");
                return;
            }

            System.out.println("\nCategoria: 1. Comida | 2. Bebida | 3. Postre\n");

            int opcion = Entrada.entero(sc, "Elija la categoria: ", 0, 3);

            if (opcion == 0) {
                System.out.println("Edicion cancelada.");
                return;
            }

            Categoria categoria = Categoria.values()[opcion - 1];

            producto.get().cambiarProducto(titulo, descripcion, precio, categoria);

            productoRepository.update(producto.get());

            System.out.println("Producto Actualizado Correctamente.");
            return;

        }

    }

}
