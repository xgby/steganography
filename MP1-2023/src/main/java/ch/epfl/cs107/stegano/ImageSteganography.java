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
        int grayImageLen = grayImage.length;
        int grayImage0Len = grayImage[0].length;
        boolean[][] imageBinary = new boolean[grayImageLen][grayImage0Len];
        imageBinary = Image.toBinary(grayImage, threshold);
        int[][] image = new int[grayImageLen][grayImage0Len];
        image = ImageSteganography.embedBW(cover, imageBinary);
        return image;
    }

    /**
     * Embed a binary image on another ARGB image (the cover)
     * @param cover Cover image
     * @param load Embedded image
     * @return ARGB image with the image embedded on the cover
     */
    public static int[][] embedBW(int[][] cover, boolean[][] load){
        ImageSteganography.assertions(cover);
        int coverLen = cover.length;
        int loadLen = load.length;
        assert (load != null);
        assert (load[0] != null);
        for (int i = 1; i < loadLen; ++i){
            assert (load[i] != null);
            assert (load[i-1].length == load[i].length);
        }
        assert (loadLen<=coverLen);
        int[][] image = new int[coverLen][cover[0].length];
        for (int i = 0; i < loadLen; ++i){
            for (int j = 0; j < load[0].length; ++j){
                image[i][j] = Bit.embedInLSB(cover[i][j], load[i][j]);
            }
        }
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
    public static boolean[][] revealBW(int[][] image) { //DONTWORK!!!!!!!!!!!!!!!!!!!!!
        ImageSteganography.assertions(image);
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

    /**
     * Assure that the given image is correct
     * @param image Image to assure
     */
    public static void assertions(int[][]image){
        assert (image != null);
        assert (image[0] != null);
        for (int i = 1; i < image.length; ++i){
            assert (image[i] != null);
            assert (image[i-1].length == image[i].length);
        }
    }

}
