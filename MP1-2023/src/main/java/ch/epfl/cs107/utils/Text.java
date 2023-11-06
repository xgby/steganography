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

        return str.getBytes(StandardCharsets.UTF_8);        // convertion d'une chaîne de caractères en un tableau de bytes, en utilisant l'encodage UTF-8
    }

    /**
     * Convert a given String into a boolean array representation
     * @implNote the bit array should be based on an <b>UTF-8</b> representation
     * @param str String to convert
     * @return <b>UTF-8</b> representation of the string in the <b>bit array</b> format
     */

    public static boolean[] toBitArray(String str){               // utilisation de la fonction  'toBitArray' du fichier 'Bit.java'
        byte[] bytes = toBytes(str);                             // conversion de la chaîne de caractères en un tableau de bytes
        boolean[] bitArray = new boolean[bytes.length * 8];     // tableau de 8 booléans 8 fois plus grand que le nombre de bytes pour contenir les bits individuels de chaque byte

        for (int i = 0; i < bytes.length; ++i) {
            boolean[] byteAsBits = Bit.toBitArray(bytes[i]);    // conversion de chaque byte en un tableau de 8 booléans (8 bits pour chaque byte)
            for (int j = 0; j < 8; ++j) {
                bitArray[i * 8 + j] = byteAsBits[j];                // Chaque bit du tableau byteAsBits est copié dans la position correcte du tableau de booléens bitArray. L'indice est calculé en prenant l'indice du byte en cours (i), le multipliant par 8 (nombre de bits par byte), puis en ajoutant l'indice du bit (j) pour obtenir la position correcte dans le bitArray.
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

        assert bitArray != null;                        // assurer que le tableau de bits n'est pas nul

        int byteCount = bitArray.length / 8;            // calcul combien de bytes seront necessaires
        byte[] bytes = new byte[byteCount];             // nouveau tableau de bytes créé pour stocker les bytes qui seront formés à partir des bits

        for (int i = 0; i < byteCount; ++i) {

            boolean[] byteAsBits = new boolean[8];         // Pour chaque byte, création d'un nouveau tableau de 8 booléens qui stockera les bits correspondants à ce byte spécifique
            for (int j = 0; j < 8; ++j) {
                byteAsBits[j] = bitArray[i * 8 + j];        // On affecte à chaque position du tableau byteAsBits le bit correspondant du tableau bitArray
            }
            bytes[i] = Bit.toByte(byteAsBits);          // utilisation de la fonction  'toByte' du fichier 'Bit.java', convertion des 8 bits en un byte réel, stocké dans le tableau de bytes bytes à l'indice actuel i
        }

        return toString(bytes);                         // convertion du tableau de bytes en une chaîne de caractères
    }
}


