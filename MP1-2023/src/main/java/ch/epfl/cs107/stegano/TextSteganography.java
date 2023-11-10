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

/**
 * <b>Task 3.2: </b>Utility class to perform Text Steganography
 *
 * @author Hamza REMMAL (hamza.remmal@epfl.ch)
 * @version 1.0.0
 * @since 1.0.0
 */
public class TextSteganography {

    // DO NOT CHANGE THIS, MORE ON THAT ON WEEK 7
    private TextSteganography(){}

    // ============================================================================================
    // =================================== EMBEDDING BIT ARRAY ====================================
    // ============================================================================================

    /**
     * Embed a bitmap message in an ARGB image
     * @param cover Cover image
     * @param message Embedded message
     * @return ARGB image with the message embedded
     */
    public static int[][] embedBitArray(int[][] cover, boolean[] message) {
        Image.assertions(cover);
        assert cover == null || message != null;        // Assertion to check that 'message' is not null if 'cover' is not null

        int coverLen = cover.length;
        int cover0Len = cover[0].length;
        int[][] imageCover = new int[coverLen][cover0Len];
        for (int i = 0; i < coverLen; ++i){
            for (int j = 0; j < cover0Len; ++j){
                int pos = coverLen*i+j;
                if (pos < message.length){
                    imageCover[i][j] = Bit.embedInLSB(cover[i][j], message[pos]);
                }else{
                    imageCover[i][j] = cover[i][j];
                }
            }
        }
        return imageCover;
    }

    /**
     * Extract a bitmap from an image
     * @param image Image to extract from
     * @return extracted message
     */
    public static boolean[] revealBitArray(int[][] image) {
        Image.assertions(image);

        if (image.length == 0 || image[0].length == 0) {            // Handling an empty image
            return new boolean[0];                                  // Returns an empty array for an empty image
        }

        boolean[][] bitsCoupe = ImageSteganography.revealBW(image);
        int bitsCoupeLen = bitsCoupe.length;
        int nombreBit = bitsCoupeLen * bitsCoupe[0].length;
        boolean[] bits = new boolean[nombreBit];
        for (int i = 0; i < bitsCoupeLen; ++i){
            for (int j = 0; j < bitsCoupe[0].length; ++j){
                int pos = bitsCoupeLen*i+j;
                bits[pos] = bitsCoupe[i][j];
            }

        }
        return bits;
    }



    // ============================================================================================
    // ===================================== EMBEDDING STRING =====================================
    // ============================================================================================

    /**
     * Embed a String message in an ARGB image
     * @param cover Cover image
     * @param message Embedded message
     * @return ARGB image with the message embedded
     */
    public static int[][] embedText(int[][] cover, byte[] message) {
        Image.assertions(cover);

        assert cover == null || message != null;         // Assertion to check that 'message' is not null if 'cover' is not null
        boolean[] messageBinary = new boolean[8*message.length];        // Convert the message into a binary representation
        for (int i = 0; i < message.length; ++i){
            for (int j = 0; j < 8; ++j){
                messageBinary[i*8+j] = Bit.toBitArray(message[i])[j];
            }
        }
        return embedBitArray(cover,  messageBinary);
    }

    /**
     * Extract a String from an image
     * @param image Image to extract from
     * @return extracted message
     */
    public static byte[] revealText(int[][] image) {
        Image.assertions(image);
        boolean[] messageBinary = revealBitArray(image);
        int bitLen = messageBinary.length/8;
        byte[] message = new byte[bitLen];
        for (int i = 0; i < bitLen; ++i){
            boolean[] messageBinaryUtile = new boolean[8];
            for (int j = 0; j < 8; ++j){ //retrieves bits 8 by 8
                messageBinaryUtile[j] = messageBinary[8*i+j];
            }
            message[i] = Bit.toByte(messageBinaryUtile);
        }
        return message;
    }

}
