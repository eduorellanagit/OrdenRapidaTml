package usuario.service;

import common.util.Pantalla;
import common.Sesion;
import common.enums.Rol;
import common.util.Clave;
import common.util.Entrada;
import common.util.Validador;
import negocio.domain.Negocio;
import negocio.repository.NegocioRepository;
import usuario.domain.Usuario;
import usuario.repository.UsuarioRepository;

import java.util.Optional;
import java.util.Scanner;


public class CuentaEmpleado {

    private final UsuarioRepository usuarioRepository;
    private final NegocioRepository negocioRepository;

    public CuentaEmpleado (UsuarioRepository usuarioRepository, NegocioRepository negocioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.negocioRepository = negocioRepository;
    }


    public Optional<Usuario> obtener (int negocioId, Rol rol) {
        return usuarioRepository.getUsuarioPorRol(negocioId, rol);
    }


    public void crear (Scanner sc, Sesion sesion, Rol rol, String nombreRol) {

        Pantalla.limpiar();
        System.out.println("=== Crear cuenta de " + nombreRol.toLowerCase() + " ===\n");
        System.out.println("El alias no se podra cambiar. Ingrese 0 en cualquier campo para cancelar y volver.\n");

        String alias = pedirAlias(sc, sesion.getNegocioId());

        if (alias == null) {
            System.out.println("Creacion cancelada.");
            return;
        }

        String clave = pedirClave(sc);

        if (clave == null) {
            System.out.println("Creacion cancelada.");
            return;
        }

        Usuario usuario = new Usuario(sesion.getNegocioId(), alias, Clave.hashear(clave), rol, sesion.getUsuarioId());
        usuarioRepository.createUsuario(usuario);

        actualizarNegocio(sesion.getNegocioId(), rol, true);

        System.out.println("Cuenta de " + nombreRol.toLowerCase() + " creada correctamente.");

    }


    public void cambiarClave (Scanner sc, Usuario usuario) {

        Pantalla.limpiar();
        System.out.println("=== Cambiar contraseña de " + usuario.getAlias() + " ===\n");
        System.out.println("Ingrese 0 para cancelar y volver.\n");

        String clave = pedirClave(sc);

        if (clave == null) {
            System.out.println("Operacion cancelada.");
            return;
        }

        usuario.cambiarClave(Clave.hashear(clave));
        usuarioRepository.updateUsuario(usuario);

        System.out.println("Contraseña actualizada correctamente.");

    }


    public void cambiarEstado (Scanner sc, Usuario usuario) {

        boolean nuevoActivo = !usuario.isActivo();

        String pregunta = nuevoActivo
                ? "Activar la cuenta de " + usuario.getAlias() + "?"
                : "Desactivar la cuenta de " + usuario.getAlias() + "? No podra iniciar sesion.";

        if (!Entrada.confirmar(sc, pregunta)) {
            System.out.println("Operacion cancelada.");
            return;
        }

        usuario.cambiarActivo(nuevoActivo);
        usuarioRepository.updateUsuario(usuario);

        System.out.println(nuevoActivo ? "Cuenta activada." : "Cuenta desactivada.");

    }


    public void eliminar (Scanner sc, Usuario usuario) {

        if (!Entrada.confirmar(sc, "Deseas eliminar la cuenta " + usuario.getAlias() + "? Esto no se puede deshacer.")) {
            System.out.println("Operacion cancelada.");
            return;
        }

        usuarioRepository.deleteUsuario(usuario);
        actualizarNegocio(usuario.getNegocioId(), usuario.getRol(), false);

        System.out.println("Cuenta eliminada correctamente.");

    }


    private void actualizarNegocio (int negocioId, Rol rol, boolean tiene) {

        Optional<Negocio> negocio = negocioRepository.getNegocioPorId(negocioId);

        if (negocio.isEmpty()) {
            return;
        }

        if (rol == Rol.MESERO) {
            negocio.get().cambiarMesero(tiene);
        } else {
            negocio.get().cambiarCocinero(tiene);
        }

        negocioRepository.updateNegocio(negocio.get());

    }


    private String pedirAlias (Scanner sc, int negocioId) {

        while (true) {

            System.out.print("Alias: ");
            String alias = sc.nextLine().trim();

            if (alias.equals("0")) {
                return null;
            }

            if (!Validador.alias(alias)) {
                System.out.println("Error: el alias debe tener de 3 a 15 caracteres: solo minusculas, numeros, punto o guion bajo.");
                continue;
            }

            if (usuarioRepository.getUsuarioPorAlias(negocioId, alias).isPresent()) {
                System.out.println("Error: ya existe una cuenta con ese alias.");
                continue;
            }

            return alias;

        }

    }


    private String pedirClave (Scanner sc) {

        while (true) {

            System.out.print("Contraseña: ");
            String clave = sc.nextLine().trim();

            if (clave.equals("0")) {
                return null;
            }

            if (!Validador.clave(clave)) {
                System.out.println("Error: la contraseña debe tener de 8 a 30 caracteres, sin espacios, con una mayuscula, una minuscula y un numero.");
                continue;
            }

            System.out.print("Repita la contraseña: ");
            String repetida = sc.nextLine().trim();

            if (repetida.equals("0")) {
                return null;
            }

            if (repetida.equals(clave)) {
                return clave;
            }

            System.out.println("Error: las contraseñas no coinciden.");

        }

    }

}
