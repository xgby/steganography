package ch.epfl.cs107.utils;

import ch.epfl.cs107.Helper;

import static ch.epfl.cs107.utils.Text.*;
import static ch.epfl.cs107.utils.Image.*;
import static ch.epfl.cs107.utils.Bit.*;
import static ch.epfl.cs107.stegano.ImageSteganography.*;
import static ch.epfl.cs107.stegano.TextSteganography.*;
import static ch.epfl.cs107.crypto.Encrypt.*;
import static ch.epfl.cs107.crypto.Decrypt.*;
import static ch.epfl.cs107.Main.*;

/**
 * <b>Task 1.1: </b>Utility class to manipulate bits
 *
 * @author Hamza REMMAL (hamza.remmal@epfl.ch)
 * @version 1.0.0
 * @since 1.0.0
 */
public final class Bit {

    // DO NOT CHANGE THIS, MORE ON THAT ON WEEK 7
    private Bit(){}

    // ============================================================================================
    // ==================================== BIT MANIPULATION ======================================
    // ============================================================================================

    /**
     * Embed a bit in a given integer bits
     * <p>
     * @param value value to embed in
     * @param m <code>true</code> to embed 1, <code>false</code> to embed 0
     * @param pos position of the bit to change
     * @return embedded value
     */
    public static int embedInXthBit(int value, boolean m, int pos) {
        assert (pos >= 0);//ensures that the pos is possible
        assert (pos <=31);
        if (m){
            int filtre = 0b1; //build a byte that has in binary only 0 but a 1 at the end
            filtre = filtre << pos; //shifts 1 to position pos
            value = value | filtre;
        }else{
            int filtre = 0b1;
            filtre = filtre << pos;//build a byte with 1 in pos 
            filtre = ~filtre;//inverse the 0 and the 1
            value = value & filtre;
        }
        return value;
    }

    /**
     * Embed a bit in the "least significant bit" (LSB)
     * <p>
     * @param value value to embed in
     * @param m <code>true</code> to embed 1, <code>false</code> to embed 0
     * @return embedded value
     */
    public static int embedInLSB(int value, boolean m){
        return Bit.embedInXthBit(value, m, 0);
    }

    /**
     * Extract a bit in a given position from a given value
     * <p>
     * @param value value to extract from
     * @param pos position of the bit to extract
     * @return <code>true</code> if the bit is '1' and <code>false</code> otherwise
     */
    public static boolean getXthBit(int value, int pos) {
        assert (pos >= 0);//ensures that the pos is possible
        assert (pos <= 31);
        int filtre = 0b1; //build a byte that has in binary only 0 but a 1 at the end
        filtre = filtre << pos; //shifts 1 to position pos
        int reste = value & filtre;
        return reste != 0b0;
    }

    /**
     * Extract the 'least significant bit' from a given value
     * <p>
     * @param value value to extract from
     * @return <code>true</code> if the bit is '1' and <code>false</code> otherwise
     */
    public static boolean getLSB(int value) {
        return Bit.getXthBit(value, 0);
    }

    // ============================================================================================
    // ==================================== BYTE MANIPULATION =====================================
    // ============================================================================================

    /**
     * Convert a byte value to the bit array representation.
     * <p>
     * Suppose we have the following input <b><code>0b00_11_01_10</code></b>. We can expect this function
     * to return the following array :
     * <b>[<code>false</code>,
     *     <code>false</code>,
     *     <code>true</code>,
     *     <code>true</code>,
     *     <code>false</code>,
     *     <code>true</code>,
     *     <code>true</code>,
     *     <code>false</code>]</b>
     * @param value byte representation of the value
     * @return bit array representation of the value
     */
    public static boolean[] toBitArray(byte value){
        boolean[] bitArray = new boolean[8];                // Create a new boolean array of size 8 to represent the bits of the byte
        for (int i = 0; i<8; ++i){                          // Loop over the 8 bits of the byte
            bitArray[7-i] = Bit.getXthBit(value, i);        // Set the bit at the 7-i position in the array (to reverse the order since bits are usually read from the end)
        }
        return bitArray;
    }

    /**
     * Convert a boolean array to a byte
     * <p>
     * Suppose we have the following input :
     * <b>[<code>false</code>,
     *     <code>false</code>,
     *     <code>true</code>,
     *     <code>true</code>,
     *     <code>false</code>,
     *     <code>true</code>,
     *     <code>true</code>,
     *     <code>false</code>]</b>
     * We can expect this function to return the following byte : <b><code>0b00_11_01_10</code></b>.
     * @param bitArray bit array representation to convert
     * @return the byte representation of the bit array
     */
    public static byte toByte(boolean[] bitArray){
        assert (bitArray != null);                      // Assert that the input array is not null and has exactly 8 elements
        assert (bitArray.length == 8);
        int constructionByte = 0;                           // Initialize an integer to build the byte value
        for (int i = 0; i < 8; ++i){                            // Loop over the 8 elements of the boolean array
            constructionByte = embedInXthBit((int)constructionByte, bitArray[i], 7-i);  // Convert each boolean to a bit in the byte being constructed, setting it in the correct position
        }
        return (byte)constructionByte;                      // Cast the constructed integer back to a byte and return it
    }

}
