package usuario.service;

import common.util.Pantalla;
import common.Sesion;
import common.enums.Rol;
import common.util.Clave;
import common.util.Entrada;
import negocio.domain.Negocio;
import negocio.repository.NegocioRepository;
import usuario.domain.Usuario;
import usuario.repository.UsuarioRepository;

import java.util.Optional;
import java.util.Scanner;

public class CrearCuenta {

    private final NegocioRepository negocioRepository;
    private final UsuarioRepository usuarioRepository;

    public CrearCuenta(NegocioRepository negocioRepository, UsuarioRepository usuarioRepository) {
        this.negocioRepository = negocioRepository;
        this.usuarioRepository = usuarioRepository;
    }


    public Optional<Sesion> crearNegocio(Scanner sc) {

        Pantalla.limpiar();
        System.out.println("=== Crear cuenta ===\n");
        System.out.println("Complete el formulario. El nombre del negocio y el alias no se podran cambiar.\n");

        String nombre = pedirNombreNegocio(sc);

        String alias = Entrada.alias(sc, "Alias de administrador: ");

        String clave = pedirClave(sc);

        Negocio negocio = new Negocio(nombre);
        negocioRepository.createNegocio(negocio);

        Usuario admin = new Usuario( negocio.getId(), alias, Clave.hashear(clave), Rol.ADMIN, null );
        usuarioRepository.createUsuario(admin);

        System.out.println("Se ha registrado correctamente.");

        return Optional.of(new Sesion(admin.getId(), negocio.getId(), alias, Rol.ADMIN));

    }


    private String pedirNombreNegocio (Scanner sc) {

        while (true) {

            String nombre = Entrada.texto(sc, "Nombre del negocio: ",
                    "el nombre debe tener de 3 a 40 caracteres: letras, numeros, espacios, guion o guion bajo.",
                    3, 40, true, true, true, true, false, false);

            if (negocioRepository.getNegocioPorNombre(nombre).isEmpty()) {
                return nombre;
            }

            System.out.println("Error: ya existe un negocio con ese nombre.");

        }

    }


    private String pedirClave (Scanner sc) {

        while (true) {

            String clave = Entrada.clave(sc, "Contraseña: ");

            System.out.print("Repita la contraseña: ");
            String claveR = sc.nextLine().trim();

            if (claveR.equals(clave)) {
                return clave;
            }

            System.out.println("Error: las contraseñas no coinciden.");

        }

    }

}
