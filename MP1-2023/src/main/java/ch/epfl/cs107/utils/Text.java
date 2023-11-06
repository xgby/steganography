package ch.epfl.cs107.utils;

import ch.epfl.cs107.Helper;

import java.nio.charset.StandardCharsets;

import static ch.epfl.cs107.utils.Text.*;
import static ch.epfl.cs107.utils.Image.*;
import static ch.epfl.cs107.utils.Bit.*;
import static ch.epfl.cs107.stegano.ImageSteganography.*;
import static ch.epfl.cs107.stegano.TextSteganography.*;
import static ch.epfl.cs107.crypto.Encrypt.*;
import static ch.epfl.cs107.crypto.Decrypt.*;
import static ch.epfl.cs107.Main.*;


/**
 * <b>Task 1.2: </b>Utility class to manipulate texts ({@link String}) objects.
 *
 * @author Hamza REMMAL (hamza.remmal@epfl.ch)
 * @version 1.0.0
 * @since 1.0.0
 */
public final class Text {

    // DO NOT CHANGE THIS, MORE ON THAT ON WEEK 7
    private Text(){}

    // ============================================================================================
    // ==================================== STRING MANIPULATION ===================================
    // ============================================================================================

    /**
     * Convert a given <b>String</b> into a <b>byte[]</b> following the <b>UTF-8</b> convention
     * @param str String to convert
     * @return bytes representation of the String in the <b>UTF-8</b> format
     */
    public static byte[] toBytes(String str) {

        return str.getBytes(StandardCharsets.UTF_8);        // conversion of a string into an array of bytes, using UTF-8 encoding
    }

    /**
     * Convert a given String into a boolean array representation
     * @implNote the bit array should be based on an <b>UTF-8</b> representation
     * @param str String to convert
     * @return <b>UTF-8</b> representation of the string in the <b>bit array</b> format
     */

    public static boolean[] toBitArray(String str){     // use of the 'toBitArray' function from the 'Bit.java' file
        assert (str != null);
        byte[] bytes = toBytes(str);                             // conversion of the string into an array of bytes
        boolean[] bitArray = new boolean[bytes.length * 8];     // an array of 8 booleans 8 times larger than the number of bytes to contain the individual bits of each byte

        for (int i = 0; i < bytes.length; ++i) {
            boolean[] byteAsBits = Bit.toBitArray(bytes[i]);    // conversion of each byte into an array of 8 booleans (8 bits for each byte)
            for (int j = 0; j < 8; ++j) {
                bitArray[i * 8 + j] = byteAsBits[j];                // Each bit of the byteAsBits array is copied into the correct position of the boolean array bitArray. The index is calculated by taking the current byte's index (i), multiplying it by 8 (number of bits per byte), then adding the bit's index (j) to get the correct position in the bitArray
            }
        }

        return bitArray;
    }

    /**
     * Convert a given <b>byte[]</b> into a <b>String</b> following the <b>UTF-8</b> convention
     * @param bytes String in the byte array format
     * @return String representation using the {@link String} type
     */
    public static String toString(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Convert a given bit array to a String
     * @param bitArray <b>UTF-8</b> compatible bit array
     * @return <b>UTF-8 String</b> representation of the bit array
     */
    public static String toString(boolean[] bitArray) {

        assert bitArray != null;                        // ensure that the bit array is not null

        int byteCount = bitArray.length / 8;            // calculate how many bytes will be necessary
        byte[] bytes = new byte[byteCount];             // a new array of bytes is created to store the bytes that will be formed from the bits

        for (int i = 0; i < byteCount; ++i) {

            boolean[] byteAsBits = new boolean[8];         // For each byte, creation of a new array of 8 booleans that will store the bits corresponding to that specific byte
            for (int j = 0; j < 8; ++j) {
                byteAsBits[j] = bitArray[i * 8 + j];        // Each position of the byteAsBits array is assigned the corresponding bit from the bitArray
            }
            bytes[i] = Bit.toByte(byteAsBits);          // use of the 'toByte' function from the 'Bit.java' file, converting the 8 bits into an actual byte, stored in the byte array bytes at the current index i
        }

        return toString(bytes);                         // conversion of the array of bytes back into a string
    }
}


