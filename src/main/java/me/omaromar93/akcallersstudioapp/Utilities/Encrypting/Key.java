package me.omaromar93.akcallersstudioapp.Utilities.Encrypting;

import java.security.*;

public final class Key {

    private PublicKey serverPublicKey;
    private final PublicKey publicKey;
    private final PrivateKey privateKey;

    public Key() {
        try {
            final KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
            keyPairGen.initialize(2048);
            final KeyPair pair = keyPairGen.generateKeyPair();

            publicKey = pair.getPublic();
            privateKey = pair.getPrivate();
        } catch (final NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public void setupServerPublicKey(final PublicKey serverPublicKey) {
        this.serverPublicKey = serverPublicKey;
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public PublicKey getServerPublicKey() {
        return serverPublicKey;
    }

}