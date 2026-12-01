package usuario.service;

import common.util.Pantalla;
import common.Sesion;
import common.util.Clave;
import negocio.domain.Negocio;
import negocio.repository.NegocioRepository;
import usuario.domain.Usuario;
import usuario.repository.UsuarioRepository;

import java.util.Optional;
import java.util.Scanner;

public class IniciarSesion {

    private final NegocioRepository negocioRepository;
    private final UsuarioRepository usuarioRepository;

    public IniciarSesion(NegocioRepository negocioRepository, UsuarioRepository usuarioRepository) {
        this.negocioRepository = negocioRepository;
        this.usuarioRepository = usuarioRepository;
    }


    public Optional<Sesion> validarCuenta (Scanner sc) {

        Pantalla.limpiar();
        System.out.println("=== Iniciar sesion ===\n");

        System.out.print("Nombre del negocio: ");
        String nombre = sc.nextLine().trim();

        System.out.print("Alias: ");
        String alias = sc.nextLine().trim();

        System.out.print("Contraseña: ");
        String clave = sc.nextLine().trim();

        Optional<Negocio> negocio = negocioRepository.getNegocioPorNombre(nombre);

        Optional<Usuario> usuario = negocio.isPresent()
                ? usuarioRepository.getUsuarioPorAlias(negocio.get().getId(), alias)
                : Optional.empty();

        if (usuario.isEmpty() || !usuario.get().isActivo() || !Clave.verificar(clave, usuario.get().getClaveHash())) {

            System.out.println("Error: los datos son incorrectos.");
            return Optional.empty();

        }

        Usuario u = usuario.get();

        System.out.println("Bienvenido, " + u.getAlias() + ".");

        return Optional.of(new Sesion(u.getId(), u.getNegocioId(), u.getAlias(), u.getRol()));

    }

}
