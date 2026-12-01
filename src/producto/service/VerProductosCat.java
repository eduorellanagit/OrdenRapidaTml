package producto.service;

import common.enums.Categoria;
import common.util.Entrada;
import common.util.Pantalla;
import common.util.Tabla;
import producto.domain.Producto;
import producto.repository.ProductoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class VerProductosCat {

    private final ProductoRepository productoRepository;

    public VerProductosCat(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }


    public void verProductosCat(Scanner sc, int negocioId) {

        Pantalla.limpiar();
        System.out.println("=== Buscar producto por Categoria ===\n");

        Categoria[] categorias = Categoria.values();

        while (true) {

            for (int i = 0; i < categorias.length; i++) {
                System.out.println((i + 1) + ". " + categorias[i]);
            }

            System.out.println("0. Volver\n");

            int opcion = Entrada.entero(sc, "Ingrese una opcion: ", 0, categorias.length);

            if (opcion == 0) {
                return;
            }

            Categoria categoria = categorias[opcion - 1];

            List<Producto> productosList = productoRepository.getProductosPorCategoria(negocioId, categoria);

            if (productosList.isEmpty()) {
                System.out.println("\nError: No se encontro productos con esta categoria.\n");
                continue;
            }

            Pantalla.limpiar();
            System.out.println("=== Productos encontrados ===\n");
            System.out.println(categoria + ":");

            List<String[]> filas = new ArrayList<>();

            for (Producto p : productosList) {

                filas.add(new String[] {
                        String.valueOf(p.getId()),
                        p.getTitulo(),
                        p.getDescripcion(),
                        "$" + p.getPrecio().toPlainString(),
                        p.isAgotado() ? "Agotado" : "Disponible"
                });

            }

            Tabla.imprimir(
                    new String[] {"ID", "Titulo", "Descripcion", "Precio unitario", "Estado"},
                    filas,
                    new int[] {6, 30, 50, 15, 10},
                    new boolean[] {true, false, false, true, false});

            return;

        }

    }

}
