package producto.service;

import common.util.Pantalla;
import common.enums.Categoria;
import common.util.Entrada;
import common.util.Validador;
import producto.domain.Producto;
import producto.repository.ProductoRepository;

import java.math.BigDecimal;
import java.util.Scanner;

public class CrearProducto {

    private final ProductoRepository productoRepository;

    public CrearProducto(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }


    public void crearProducto(Scanner sc, int negocioId) {

        Pantalla.limpiar();
        System.out.println("=== Crear producto ===\n");
        System.out.println("Ingrese 0 en cualquier campo para cancelar y volver.\n");

        String titulo = Entrada.textoOCero(sc, "Titulo: ",
                "el titulo debe tener de 2 a 30 caracteres.",
                2, 30, true, true, true, true, true, true);

        if (titulo == null) {
            System.out.println("Creacion cancelada.");
            return;
        }

        String descripcion = Entrada.textoOCero(sc, "Descripcion: ",
                "la descripcion es obligatoria y debe tener de 3 a 50 caracteres.",
                3, 50, true, true, true, true, true, true);

        if (descripcion == null) {
            System.out.println("Creacion cancelada.");
            return;
        }

        BigDecimal precio = Entrada.precioOCero(sc, "Precio: ", Validador.PRECIO_MAXIMO);

        if (precio == null) {
            System.out.println("Creacion cancelada.");
            return;
        }

        System.out.println("\nCategoria: 1. Comida | 2. Bebida | 3. Postre\n");

        int opcion = Entrada.entero(sc, "Elija la categoria: ", 0, 3);

        if (opcion == 0) {
            System.out.println("Creacion cancelada.");
            return;
        }

        Categoria categoria = Categoria.values()[opcion - 1];

        Producto producto = new Producto(negocioId, titulo, descripcion, precio, categoria);

        productoRepository.create(producto);

        System.out.println("Producto creado correctamente.");

    }

}
