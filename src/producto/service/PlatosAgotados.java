package producto.service;

import common.Sesion;
import common.enums.Categoria;
import common.util.Pantalla;
import common.util.Tabla;
import producto.domain.Producto;
import producto.repository.ProductoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class PlatosAgotados {

    private final ProductoRepository productoRepository;
    private final EditarProductoEstado editarProductoEstado;

    public PlatosAgotados(ProductoRepository productoRepository, EditarProductoEstado editarProductoEstado) {
        this.productoRepository = productoRepository;
        this.editarProductoEstado = editarProductoEstado;
    }


    public void gestionar(Scanner sc, Sesion sesion) {

        Pantalla.limpiar();
        System.out.println("=== Platos agotados ===\n");

        List<Producto> productos = productoRepository.getProductos(sesion.getNegocioId());

        if (productos.isEmpty()) {
            System.out.println("Error: no hay productos creados.");
            return;
        }

        boolean primero = true;

        for (Categoria categoria : Categoria.values()) {

            List<String[]> filas = new ArrayList<>();

            for (Producto p : productos) {

                if (p.getCategoria() == categoria) {
                    filas.add(new String[] {String.valueOf(p.getId()), p.getTitulo(), p.isAgotado() ? "AGOTADO" : "Disponible"});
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
                    new String[] {"ID", "Titulo", "Estado"},
                    filas,
                    new int[] {6, 30, 10},
                    new boolean[] {true, false, false});

        }

        System.out.println();


        editarProductoEstado.elegirYCambiar(sc, sesion.getNegocioId());

    }

}
