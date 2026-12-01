package producto.menu;

import common.Sesion;
import common.util.Entrada;
import common.util.Pantalla;
import producto.service.*;

import java.util.Scanner;

public class ProductoMenu {

    private final Scanner sc;
    private final CrearProducto crearProducto;
    private final VerProductosCat verProductosCat;
    private final EditarProducto editarProducto;
    private final EliminarProducto eliminarProducto;
    private final EditarProductoEstado editarProductoEstado;

    public ProductoMenu (Scanner sc, CrearProducto crearProducto, VerProductosCat verProductosCat, EditarProducto editarProducto, EliminarProducto eliminarProducto, EditarProductoEstado editarProductoEstado) {
        this.sc = sc;
        this.crearProducto = crearProducto;
        this.verProductosCat = verProductosCat;
        this.editarProducto = editarProducto;
        this.eliminarProducto = eliminarProducto;
        this.editarProductoEstado = editarProductoEstado;
    }


    public void iniciar (Sesion sesion) {

        int op;

        do {

            Pantalla.limpiar();

            System.out.println("=== Administracion > Productos ===\n");
            System.out.println("1. Crear producto");
            System.out.println("2. Ver productos por categoria");
            System.out.println("3. Editar producto");
            System.out.println("4. Eliminar producto");
            System.out.println("5. Marcar agotado o disponible");
            System.out.println("0. Volver\n");

            op = Entrada.entero(sc, "Elija su opcion: ", 0, 5);

            switch (op) {

                case 1 -> crearProducto.crearProducto(sc, sesion.getNegocioId());
                case 2 -> verProductosCat.verProductosCat(sc, sesion.getNegocioId());
                case 3 -> editarProducto.editarProducto(sc, sesion.getNegocioId());
                case 4 -> eliminarProducto.eliminarProducto(sc, sesion.getNegocioId());
                case 5 -> editarProductoEstado.cambiarEstado(sc, sesion.getNegocioId());

            }

            if (op != 0) {
                Pantalla.pausar(sc);
            }

        } while (op != 0);

    }

}
