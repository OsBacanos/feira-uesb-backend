package com.github.OsBacanos.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Senha {
    private static final int ITERACOES = 600_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Senha() {}

    static String validarEGerarHash(String senha, boolean obrigatoria) {
        if (senha == null && !obrigatoria) {
            return null;
        }
        if (senha == null || senha.length() < 8 || senha.length() > 128 || senha.codePoints().noneMatch(Character::isUpperCase) || senha.codePoints().noneMatch(c -> !Character.isLetterOrDigit(c) && !Character.isWhitespace(c) && !Character.isISOControl(c))) {
            throw new RegraDeNegocio(
                400,
                "A senha deve ter de 8 a 128 caracteres, uma maiúscula e um caractere especial.");
        }

        return gerarHash(senha);
    }

    public static String gerarHash(String senha) {
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        Base64.Encoder encoder = Base64.getEncoder();

        return "pbkdf2-sha256$" + encoder.encodeToString(sal) + "$" + encoder.encodeToString(derivar(senha, sal));
    }

    public static boolean confere(String senha, String hash) {
        String[] partes = hash.split("\\$", -1);

        if (partes.length != 3 || !partes[0].equals("pbkdf2-sha256")) {
            return false;
        }
        try {
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] sal = decoder.decode(partes[1]);
            byte[] chave = decoder.decode(partes[2]);

            return sal.length == 16 && chave.length == 32 && MessageDigest.isEqual(chave, derivar(senha, sal));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(String senha, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), sal, ITERACOES, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 indisponível.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
