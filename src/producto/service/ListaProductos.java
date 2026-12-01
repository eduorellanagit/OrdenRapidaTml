package producto.service;

import common.enums.Categoria;
import common.util.Tabla;
import producto.domain.Producto;
import producto.repository.ProductoRepository;

import java.util.ArrayList;
import java.util.List;


final class ListaProductos {

    private ListaProductos() {}


    static boolean mostrar (ProductoRepository productoRepository, int negocioId) {

        List<Producto> productos = productoRepository.getProductos(negocioId);

        if (productos.isEmpty()) {
            System.out.println("No hay productos cargados.");
            return false;
        }

        boolean primero = true;

        for (Categoria categoria : Categoria.values()) {

            List<String[]> filas = new ArrayList<>();

            for (Producto p : productos) {

                if (p.getCategoria() == categoria) {

                    filas.add(new String[] {
                            String.valueOf(p.getId()),
                            p.getTitulo(),
                            "$" + p.getPrecio().toPlainString(),
                            p.isAgotado() ? "Agotado" : "Disponible"
                    });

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
                    new String[] {"ID", "Titulo", "Precio unitario", "Estado"},
                    filas,
                    new int[] {6, 30, 15, 10},
                    new boolean[] {true, false, true, false});

        }

        System.out.println();

        return true;

    }

}
