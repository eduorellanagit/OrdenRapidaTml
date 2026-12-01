import common.config.Conexion;
import menu.AdminMenu;
import menu.CocinaMenu;
import menu.InicioMenu;
import menu.MeseroMenu;
import negocio.menu.MesaMenu;
import negocio.menu.NegocioMenu;
import negocio.repository.MesaRepository;
import negocio.repository.MesaRepositoryImpl;
import negocio.repository.NegocioRepository;
import negocio.repository.NegocioRepositoryImpl;
import negocio.service.CrearMesa;
import negocio.service.EliminarMesa;
import negocio.service.VerMesas;
import producto.menu.ProductoMenu;
import producto.repository.ProductoRepository;
import producto.repository.ProductoRepositoryImpl;
import producto.service.*;
import ticket.menu.HistorialMenu;
import ticket.service.CrearOrden;
import ticket.service.OrdenesEnProceso;
import ticket.service.OrdenesNuevas;
import ticket.service.VerAvisosCocina;
import ticket.service.VerHistorial;
import ticket.service.VerOrdenesEspera;
import ticket.service.VerOrdenesPreparacion;
import ticket.service.VerOrdenesTerminadas;
import ticket.repository.TicketRepository;
import ticket.repository.TicketRepositoryImpl;
import usuario.menu.CuentaMenu;
import usuario.repository.UsuarioRepository;
import usuario.repository.UsuarioRepositoryImpl;
import usuario.service.CrearCuenta;
import usuario.service.CuentaEmpleado;
import usuario.service.IniciarSesion;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Conexion conexion = new Conexion();

        try {

            NegocioRepository negocioRepository = new NegocioRepositoryImpl(conexion.get());
            UsuarioRepository usuarioRepository = new UsuarioRepositoryImpl(conexion.get());
            ProductoRepository productoRepository = new ProductoRepositoryImpl(conexion.get());
            MesaRepository mesaRepository = new MesaRepositoryImpl(conexion.get());
            TicketRepository ticketRepository = new TicketRepositoryImpl(conexion.get());


            CrearCuenta crearCuenta = new CrearCuenta(negocioRepository, usuarioRepository);
            IniciarSesion iniciarSesion = new IniciarSesion(negocioRepository, usuarioRepository);

            CrearProducto crearProducto = new CrearProducto(productoRepository);
            VerProductosCat verProductosCat = new VerProductosCat(productoRepository);
            EditarProducto editarProducto = new EditarProducto(productoRepository);
            EliminarProducto eliminarProducto = new EliminarProducto(productoRepository);
            EditarProductoEstado editarProductoEstado = new EditarProductoEstado(productoRepository);

            CuentaEmpleado cuentaEmpleado = new CuentaEmpleado(usuarioRepository, negocioRepository);
            VerHistorial verHistorial = new VerHistorial(ticketRepository);
            OrdenesNuevas ordenesNuevas = new OrdenesNuevas(ticketRepository);
            OrdenesEnProceso ordenesEnProceso = new OrdenesEnProceso(ticketRepository);
            PlatosAgotados platosAgotados = new PlatosAgotados(productoRepository, editarProductoEstado);

            CrearOrden crearOrden = new CrearOrden(mesaRepository, productoRepository, ticketRepository);
            VerOrdenesEspera verOrdenesEspera = new VerOrdenesEspera(ticketRepository);
            VerOrdenesPreparacion verOrdenesPreparacion = new VerOrdenesPreparacion(ticketRepository);
            VerOrdenesTerminadas verOrdenesTerminadas = new VerOrdenesTerminadas(ticketRepository);
            VerAvisosCocina verAvisosCocina = new VerAvisosCocina(ticketRepository);

            CrearMesa crearMesa = new CrearMesa(mesaRepository);
            VerMesas verMesas = new VerMesas(mesaRepository);
            EliminarMesa eliminarMesa = new EliminarMesa(mesaRepository);


            AdminMenu adminMenu = new AdminMenu (

                    sc,
                    new ProductoMenu(sc, crearProducto, verProductosCat,
                            editarProducto, eliminarProducto, editarProductoEstado),
                    new MesaMenu(sc, crearMesa, verMesas, eliminarMesa),
                    new CuentaMenu(sc, cuentaEmpleado),
                    new HistorialMenu(sc, verHistorial),
                    new NegocioMenu(sc, negocioRepository)

            );

            InicioMenu inicioMenu = new InicioMenu(

                    sc,
                    crearCuenta,
                    iniciarSesion,
                    adminMenu,
                    new MeseroMenu(sc, crearOrden, verOrdenesEspera,
                            verOrdenesPreparacion, verOrdenesTerminadas, verAvisosCocina),
                    new CocinaMenu(sc, ordenesNuevas, ordenesEnProceso, platosAgotados)

            );

            inicioMenu.iniciar();

        } finally {
            conexion.cerrar();
        }

    }

}
