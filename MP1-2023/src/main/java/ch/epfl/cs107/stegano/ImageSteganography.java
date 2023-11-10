package ch.epfl.cs107.stegano;

import ch.epfl.cs107.Helper;
import ch.epfl.cs107.utils.Bit;
import ch.epfl.cs107.utils.Image;

import static ch.epfl.cs107.utils.Text.*;
import static ch.epfl.cs107.utils.Image.*;
import static ch.epfl.cs107.utils.Bit.*;
import static ch.epfl.cs107.stegano.ImageSteganography.*;
import static ch.epfl.cs107.stegano.TextSteganography.*;
import static ch.epfl.cs107.crypto.Encrypt.*;
import static ch.epfl.cs107.crypto.Decrypt.*;
import static ch.epfl.cs107.Main.*;
import ch.epfl.cs107.crypto.Encrypt;
import ch.epfl.cs107.crypto.Decrypt;
import java.nio.charset.StandardCharsets;
import static ch.epfl.cs107.utils.Text.toString;
import ch.epfl.cs107.utils.Text;

/**
 * <b>Task 3.1: </b>Utility class to perform Image Steganography
 *
 * @author Hamza REMMAL (hamza.remmal@epfl.ch)
 * @version 1.0.0
 * @since 1.0.0
 */
public final class ImageSteganography {

    // DO NOT CHANGE THIS, MORE ON THAT ON WEEK 7
    private ImageSteganography(){}

    // ============================================================================================
    // ================================== EMBEDDING METHODS =======================================
    // ============================================================================================

    /**
     * Embed an ARGB image on another ARGB image (the cover)
     * @param cover Cover image
     * @param argbImage Embedded image
     * @param threshold threshold to use for binary conversion
     * @return ARGB image with the image embedded on the cover
     */
    public static int[][] embedARGB(int[][] cover, int[][] argbImage, int threshold){//DONT PASSED THE TEST REAL IMAGE
        ImageSteganography.assertions(cover);
        ImageSteganography.assertions(argbImage);
        int[][] image = new int[argbImage.length][argbImage[0].length];
        image = ImageSteganography.embedGray(cover, argbImage, threshold);
        return image;
    }

    /**
     * Embed a Gray scaled image on another ARGB image (the cover)
     * @param cover Cover image
     * @param grayImage Embedded image
     * @param threshold threshold to use for binary conversion
     * @return ARGB image with the image embedded on the cover
     */
    public static int[][] embedGray(int[][] cover, int[][] grayImage, int threshold){
        ImageSteganography.assertions(cover);
        ImageSteganography.assertions(grayImage);
        assert cover != null : "Cover image is null";
        assert grayImage != null : "Gray image is null";
        assert cover.length > 0 && cover[0].length > 0 : "Cover image is empty";
        assert grayImage.length > 0 && grayImage[0].length > 0 : "Gray image is empty";

        int grayImageLen = grayImage.length;
        int grayImage0Len = grayImage[0].length;
        int[][] greyImage = new int[grayImageLen][grayImage0Len];
        for (int i = 0; i < grayImageLen; ++i){
            for (int j = 0; j <grayImage0Len; ++j){
                   greyImage[i][j] = Image.gray(grayImage[i][j]);
            }
        }
        boolean[][] imageBinary = new boolean[grayImageLen][grayImage0Len];
        imageBinary = Image.toBinary(greyImage, threshold);
        int[][] image = new int[grayImageLen][grayImage0Len];
        image = ImageSteganography.embedBW(cover, imageBinary);


        return image;
    }

    /**
     * Fulled the image with the pixel of the position that weren't in load
     * @param cover Cover image
     * @param image image to full
     * @param xBeginning the beginning in the horizontal orientation
     * @param xEnding the ending int the horizontal orientation
     * @param yBeginning the beginning in the vertical orientation
     * @param yEnding the ending in the vertical orientation
     */
    public static void fullingImage(int[][] cover, int[][]image, int xBeginning, int xEnding, int yBeginning, int yEnding){
        for (int i = yBeginning; i < yEnding; ++i){ //full after the load
            for (int j = xBeginning; j < xEnding; ++j){
                image[i][j] = cover[i][j];
            }
        }
    }

    /**
     * Embed a binary image on another ARGB image (the cover)
     * @param cover Cover image
     * @param load Embedded image
     * @return ARGB image with the image embedded on the cover
     */
    public static int[][] embedBW(int[][] cover, boolean[][] load){
        ImageSteganography.assertions(cover);
        ImageSteganography.assertions(load);
        int coverLen = cover.length;
        int loadLen = load.length;
        int cover0Len = cover[0].length;
        int load0Len = load[0].length;
        assert (loadLen<=coverLen);
        int[][] image = new int[coverLen][cover0Len];
        for (int i = 0; i < loadLen; ++i){ //full the load in the cover
            for (int j = 0; j < load0Len; ++j){
                image[i][j] = Bit.embedInLSB(cover[i][j], load[i][j]);
            }
        }
        ImageSteganography.fullingImage(cover, image, 0, load0Len, loadLen, coverLen); //full below the load
        ImageSteganography.fullingImage(cover, image, load0Len, cover0Len, 0, coverLen); //full after the load
        return image;
    }

    // ============================================================================================
    // =================================== REVEALING METHODS ======================================
    // ============================================================================================

    /**
     * Reveal a binary image from a given image
     * @param image Image to reveal from
     * @return binary representation of the hidden image
     */
    public static boolean[][] revealBW(int[][] image) {  //DONTWORK!!!!!!!!!!!!!!!!!!!!!
        ImageSteganography.assertions(image);
        assert image != null : "Image is null";
        assert image.length > 0 && image[0].length > 0 : "Image is empty";
        int imageLen = image.length;
        int image0Len = image[0].length;
        boolean[][] newImage = new boolean[imageLen][image0Len];
        for (int i = 0; i < imageLen; ++i){
            for (int j = 0; j < image0Len; ++j){
                newImage[i][j] = Bit.getLSB(image[i][j]);
            }
        }
        return newImage;
    }

// ============================================================================================
// =================================== TEXT STEGANOGRAPHY ======================================
// ============================================================================================

    /**
     * Embed a text message into an image after encrypting it.
     * @param cover Cover image
     * @param message Message to embed
     * @param encryptionMethodName Name of the encryption method
     * @param key Encryption key
     * @return Image with embedded text
     */

    public static int[][] embedText(int[][] cover, byte[] message, String encryptionMethodName, byte[] key) {
        // Define a variable to hold the encrypted message
        byte[] encryptedMessage;

        // Determine the encryption method and encrypt the message accordingly
        switch (encryptionMethodName) {
            case "caesar":
                // Use Caesar cipher for encryption
                encryptedMessage = Encrypt.caesar(message, key[0]);
                break;
            case "vigenere":
                // Use Vigenere cipher for encryption
                encryptedMessage = Encrypt.vigenere(message, key);
                break;
            case "xor":
                // Use XOR cipher for encryption
                encryptedMessage = Encrypt.xor(message, key[0]);
                break;
            case "oneTimePad":
                // Use One-Time Pad for encryption
                encryptedMessage = Encrypt.oneTimePad(message, key);
                break;
            case "cbc":
                // Use Cipher Block Chaining for encryption
                encryptedMessage = Encrypt.cbc(message, key);
                break;
            default:
                // Assert failure on invalid encryption method
                assert false : "Invalid encryption method name";
                return null;
        }

        // Convert the encrypted message to a bit array
        boolean[] bitArray = toBitArray(new String(encryptedMessage, StandardCharsets.UTF_8));

        // Embed the bit array into the cover image
        return embedBitArray(cover, bitArray);
    }



    /**
     * Reveal and decrypt a text message from an image.
     * @param cover Cover image
     * @param encryptionMethodName Name of the decryption method
     * @param key Decryption key
     * @return Decrypted text message
     */

    public static byte[] revealText(int[][] cover, String encryptionMethodName, byte[] key) {
        // Extract the bit array from the cover image
        boolean[] bitArray = revealBitArray(cover);

        // Convert the bit array back into a String
        String extractedText = Text.toString(bitArray);
        // Define a variable to hold the decrypted message
        byte[] decryptedMessage;

        // Determine the decryption method and decrypt the message accordingly
        switch (encryptionMethodName) {
            case "caesar":
                // Use Caesar cipher for decryption
                decryptedMessage = Decrypt.caesar(extractedText.getBytes(StandardCharsets.UTF_8), key[0]);
                break;
            case "vigenere":
                // Use Vigenere cipher for decryption
                decryptedMessage = Decrypt.vigenere(extractedText.getBytes(StandardCharsets.UTF_8), key);
                break;
            case "xor":
                // Use XOR cipher for decryption
                decryptedMessage = Decrypt.xor(extractedText.getBytes(StandardCharsets.UTF_8), key[0]);
                break;
            case "oneTimePad":
                // Use One-Time Pad for decryption
                decryptedMessage = Decrypt.oneTimePad(extractedText.getBytes(StandardCharsets.UTF_8), key);
                break;
            case "cbc":
                // Use Cipher Block Chaining for decryption
                decryptedMessage = Decrypt.cbc(extractedText.getBytes(StandardCharsets.UTF_8), key);
                break;
            default:
                // Assert failure on invalid decryption method
                assert false : "Invalid decryption method name";
                return null;
        }

        // Return the decrypted message
        return decryptedMessage;
    }





// ============================================================================================
// =================================== ASSERTION METHODS ======================================
// ============================================================================================

    /**
     * Assure that the given image is correct
     * @param image Image to assure
     */
    public static void assertions(int[][] image){
        assert image != null; // Vérifie que l'image n'est pas nulle

        if (image.length > 0) {
            assert image[0] != null;
            for (int i = 1; i < image.length; ++i) {
                assert image[i] != null;
                assert image[i-1].length == image[i].length;
            }
        }
    }

    /**
     * Assure that the given image is correct
     * @param image Image to assure
     */
    public static void assertions(boolean[][] image){
        assert image != null; // Vérifie que l'image n'est pas nulle

        if (image.length > 0) {
            assert image[0] != null;
            for (int i = 1; i < image.length; ++i) {
                assert image[i] != null;
                assert image[i-1].length == image[i].length;
            }
        }
    }

}

