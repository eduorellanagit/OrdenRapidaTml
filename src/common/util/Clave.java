package common.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

public final class Clave {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 120_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;

    private Clave() {}


    public static String hashear (String clave) {

        byte[] sal = new byte[BYTES_SAL];

        new SecureRandom().nextBytes(sal);

        byte[] hash = calcular(clave, sal);

        return Base64.getEncoder().encodeToString(sal) + ":" + Base64.getEncoder().encodeToString(hash);

    }


    public static boolean verificar (String clave, String guardado) {

        if (guardado == null || !guardado.contains(":")) {
            return false;
        }

        String[] partes = guardado.split(":");

        byte[] sal = Base64.getDecoder().decode(partes[0]);
        byte[] esperado = Base64.getDecoder().decode(partes[1]);

        return MessageDigest.isEqual(esperado, calcular(clave, sal));

    }


    private static byte[] calcular(String clave, byte[] sal) {

        try {

            PBEKeySpec especificacion = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, BITS_HASH);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacion).getEncoded();

        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("No se pudo calcular el hash de la clave", e);
        }

    }

}
