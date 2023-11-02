package ch.epfl.cs107.crypto;

import ch.epfl.cs107.Helper;

import static ch.epfl.cs107.utils.Text.*;
import static ch.epfl.cs107.utils.Image.*;
import static ch.epfl.cs107.utils.Bit.*;
import static ch.epfl.cs107.stegano.ImageSteganography.*;
import static ch.epfl.cs107.stegano.TextSteganography.*;
import static ch.epfl.cs107.crypto.Encrypt.*;
import static ch.epfl.cs107.crypto.Decrypt.*;
import static ch.epfl.cs107.Main.*;
import java.util.Arrays;

//comentaire
/**
 * <b>Task 2: </b>Utility class to decrypt a given cipher text.
 *
 * @author Hamza REMMAL (hamza.remmal@epfl.ch)
 * @version 1.0.0
 * @since 1.0.0
 */
public final class Decrypt {

    // DO NOT CHANGE THIS, MORE ON THAT ON WEEK 7
    private Decrypt(){}

    // ============================================================================================
    // ================================== CAESAR'S ENCRYPTION =====================================
    // ============================================================================================

    /**
     * Method to decode a byte array message using a single character key
     * <p>
     * @param cipher Cipher message to decode
     * @param key Key to decode with
     * @return decoded message
     */
    public static byte[] caesar(byte[] cipher, byte key) {

        byte[] decoded = new byte[cipher.length];
        for (int i = 0; i < cipher.length; i++) {

            // Convertion en int pour éviter les problèmes de débordement
            int decodedByte = ((cipher[i] & 0xFF) - (key & 0xFF)) % 256;    // conversion en une valeur entière non signée entre 0 et 255
                                                                            // La taille de l'alphabet dans le cas des bytes est 256 (de -128 à 127)
            if (decodedByte < 0) {          // Si le résultat est négatif, ramener dans l'intervalle [0, 255]
                decodedByte += 256;
            }

            decodedByte = decodedByte > 127 ? decodedByte - 256 : decodedByte;  // Réajustement pour ramener dans l'intervalle [-128, 127]

            decoded[i] = (byte) decodedByte;    // Convertion en byte et stockage dans le tableau 'decoded'
        }
        return decoded;
    }


    // ============================================================================================
    // =============================== VIGENERE'S ENCRYPTION ======================================
    // ============================================================================================

    /**
     * Method to encode a byte array using a byte array keyword
     * @param cipher Cipher message to decode
     * @param keyword Key to decode with
     * @return decoded message
     */
    public static byte[] vigenere(byte[] cipher, byte[] keyword) {
        byte[] decoded = new byte[cipher.length];
        for (int i = 0; i < cipher.length; i++) {
            int keyIndex = i % keyword.length;           // calcul de l'indice 'keyIndex' ppur l'utilisation de la clé 'keyword'
            int decodedByte = ((cipher[i] & 0xFF) - (keyword[keyIndex] & 0xFF)) % 256;      // Décrypte le byte courant en soustrayant la valeur du byte de la clé 'keyword' du byte du message crypté 'cipher'

            if (decodedByte < 0) { // Ajustement si la valeur est négative
                decodedByte += 256;
            }

            if (decodedByte > 127) { // Réajustement si la valeur dépasse la plage des bytes
                decodedByte -= 256;
            }

            decoded[i] = (byte) decodedByte;
        }
        return decoded;
    }


    // ============================================================================================
    // =================================== CBC'S ENCRYPTION =======================================
    // ============================================================================================

    /**
     * Method to decode cbc-encrypted ciphers
     * @param cipher message to decode
     * @param iv the pad of size BLOCKSIZE we use to start the chain encoding
     * @return decoded message
     */
    public static byte[] cbc(byte[] cipher, byte[] iv) {
        int blockSize = iv.length;
        byte[] decrypted = new byte[cipher.length];
        byte[] previousBlock = Arrays.copyOf(iv, blockSize);

        for (int i = 0; i < cipher.length; i += blockSize) {
            byte[] currentBlock = Arrays.copyOfRange(cipher, i, Math.min(cipher.length, i + blockSize));

            // Decrypt the current block by XORing it with the previous encrypted block
            for (int j = 0; j < currentBlock.length; j++) {
                decrypted[i + j] = (byte) (currentBlock[j] ^ previousBlock[j]);
            }

            // Update the 'previousBlock' to the current ciphertext block for the next iteration
            previousBlock = Arrays.copyOf(currentBlock, blockSize);
        }

        return decrypted;
    }



    // ============================================================================================
    // =================================== XOR'S ENCRYPTION =======================================
    // ============================================================================================

    /**
     * Method to decode xor-encrypted ciphers
     * @param cipher text to decode
     * @param key the byte we will use to XOR
     * @return decoded message
     */
    public static byte[] xor(byte[] cipher, byte key) {
        byte[] plainText = new byte[cipher.length];    // Création d'un tableau pour le texte déchiffré

        for (int i = 0; i < cipher.length; i++) {       //parcours du tableau 'cipher'
            plainText[i] = (byte) (cipher[i] ^ key);  // Application du XOR avec la clé sur chaque byte du 'cipher'
        }

        return plainText;
    }



    // ============================================================================================
    // =================================== ONETIME'S PAD ENCRYPTION ===============================
    // ============================================================================================

    /**
     * Method to decode otp-encrypted ciphers
     * @param cipher text to decode
     * @param pad the one-time pad to use
     * @return decoded message
     */
    public static byte[] oneTimePad(byte[] cipher, byte[] pad) {
        // Assert that the pad is at least as long as the cipher
        assert pad.length >= cipher.length : "Pad is shorter than the cipher text.";

        byte[] decoded = new byte[cipher.length];       //tableau contenant le message déchiffré

        for (int i = 0; i < cipher.length; i++) {
            decoded[i] = (byte) (cipher[i] ^ pad[i]);       // operation XOR effectuée entre chaque byte du message chiffré et le byte correspondant du pad, stocké dans le tableau 'decoded'
        }

        return decoded;
    }

}
