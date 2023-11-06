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
/**
 * <b>Task 2: </b>Utility class to encrypt a given plain text.
 *
 * @author Hamza REMMAL (hamza.remmal@epfl.ch)
 * @version 1.0.0
 * @since 1.0.0
 */
public final class Encrypt {

    // DO NOT CHANGE THIS, MORE ON THAT ON WEEK 7
    private Encrypt(){}

    // ============================================================================================
    // ================================== CAESAR'S ENCRYPTION =====================================
    // ============================================================================================

    /**
     * Method to encode a byte array message using a single character key
     * the key is simply added to each byte of the original message
     *
     * @param plainText The byte array representing the string to encode
     * @param key the byte corresponding to the char we use to shift
     * @return an encoded byte array
     */
    public static byte[] caesar(byte[] plainText, byte key) {
        byte[] encoded = new byte[plainText.length];    // 'encoded' array of the same size as the 'plainText' text
        for (int i = 0; i < plainText.length; ++i) {    // iterate over each element of the 'plainText' array
            int shifted = (plainText[i] + key);         // for each element of the array, we add the value of 'key' to the byte (operation performed on ints)

            encoded[i] = (byte) shifted;                // conversion of the addition result into a byte -> stored in the 'encoded' array
                                                        // The conversion to byte handles "modulo 256" due to overflow
        }
        return encoded;
    }




    // ============================================================================================
    // =============================== VIGENERE'S ENCRYPTION ======================================
    // ============================================================================================

    /**
     * Method to encode a byte array using a byte array keyword
     * The keyword is repeated along the message to encode
     * The bytes of the keyword are added to those of the message to encode
     * @param plainText the byte array representing the message to encode
     * @param keyword the byte array representing the key used to perform the shift
     * @return an encoded byte array
     */
    public static byte[] vigenere(byte[] plainText, byte[] keyword) {
        byte[] encoded = new byte[plainText.length];
        for (int i = 0; i < plainText.length; ++i) {
            int keyIndex = i % keyword.length;          // calculation of the 'keyIndex' in the 'keyword' key corresponding to the current index of the 'plainText'
            int encodedByte = ((plainText[i] & 0xFF) + (keyword[keyIndex] & 0xFF)) % 256;       // encryption of the byte by adding the value of the corresponding byte in the 'keyword' key.
                                                                                                // Ensure that the byte is treated as an unsigned value for the calculation
            if (encodedByte > 127) {        // Readjustment if the value exceeds the byte range
                encodedByte -= 256;
            }

            encoded[i] = (byte) encodedByte;    // result converted to byte and stored in the 'encoded' array.
        }
        return encoded;
    }



    // ============================================================================================
    // =================================== CBC'S ENCRYPTION =======================================
    // ============================================================================================

    /**
     * Method applying a basic chain block counter of XOR without encryption method.
     * @param plainText the byte array representing the string to encode
     * @param iv the pad of size BLOCKSIZE we use to start the chain encoding
     * @return an encoded byte array
     */
    public static byte[] cbc(byte[] plainText, byte[] iv) {

        int blockSize = iv.length;
        byte[] encrypted = new byte[plainText.length];
        byte[] previousBlock = Arrays.copyOf(iv, blockSize);

        for (int i = 0; i < plainText.length; i += blockSize) {
            byte[] currentBlock = Arrays.copyOfRange(plainText, i, Math.min(plainText.length, i + blockSize));

            // XOR the current block with the previous block (or IV for the first block)
            for (int j = 0; j < currentBlock.length; ++j) {
                currentBlock[j] ^= previousBlock[j];
            }

            // Copy the encrypted block into the 'encrypted' array
            System.arraycopy(currentBlock, 0, encrypted, i, currentBlock.length);

            // Update the 'previousBlock' for the next iteration
            previousBlock = Arrays.copyOf(currentBlock, blockSize);
        }

        return encrypted;
    }


    // ============================================================================================
    // =================================== XOR'S ENCRYPTION =======================================
    // ============================================================================================

    /**
     * Method to encode a byte array using a XOR with a single byte long key
     * @param plainText the byte array representing the string to encode
     * @param key the byte we will use to XOR
     * @return an encoded byte array
     */
    public static byte[] xor(byte[] plainText, byte key) {
        byte[] cipherText = new byte[plainText.length];    // Creation of an array for the encrypted text

        for (int i = 0; i < plainText.length; ++i) {       // iterate over each element of the 'plainText' array
            cipherText[i] = (byte) (plainText[i] ^ key);  // Applying XOR with the key on each byte
        }

        return cipherText;
    }


    // ============================================================================================
    // =================================== ONETIME'S PAD ENCRYPTION ===============================
    // ============================================================================================

    /**
     * Method to encode a byte array using a one-time pad of the same length.
     *  The method XOR them together.
     * @param plainText the byte array representing the string to encode
     * @param pad the one-time pad
     * @return an encoded byte array
     */
    public static byte[] oneTimePad(byte[] plainText, byte[] pad) {
        assert pad.length >= plainText.length : "The pad must be at least as long as the plain text.";

        byte[] encoded = new byte[plainText.length];    // array to store the encrypted text
        for (int i = 0; i < plainText.length; ++i) {
            encoded[i] = (byte) (plainText[i] ^ pad[i]);    // XOR operation performed between each byte of the text and the corresponding byte of the pad, stored in the 'encoded' array
        }
        return encoded;
    }

    /**
     * Method to encode a byte array using a one-time pad
     * @param plainText Plain text to encode
     * @param pad Array containing the used pad after the execution
     * @param result Array containing the result after the execution
     */
    public static void oneTimePad(byte[] plainText, byte[] pad, byte[] result) {
        assert pad.length >= plainText.length : "The pad must be at least as long as the plain text.";
        assert result.length >= plainText.length : " Result array is not long enough.";

        for (int i = 0; i < plainText.length; ++i) {
            result[i] = (byte) (plainText[i] ^ pad[i]);     // XOR operation between each byte of the 'plainText' and the corresponding 'pad', result stored in the 'result' array.
        }
    }

}