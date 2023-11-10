package ch.epfl.cs107.utils;

import ch.epfl.cs107.Helper;
import ch.epfl.cs107.stegano.ImageSteganography;

import static ch.epfl.cs107.utils.Text.*;
import static ch.epfl.cs107.utils.Image.*;
import static ch.epfl.cs107.utils.Bit.*;
import static ch.epfl.cs107.stegano.ImageSteganography.*;
import static ch.epfl.cs107.stegano.TextSteganography.*;
import static ch.epfl.cs107.crypto.Encrypt.*;
import static ch.epfl.cs107.crypto.Decrypt.*;
import static ch.epfl.cs107.Main.*;

/**
 * <b>Task 1.3: </b>Utility class to manipulate ARGB images
 *
 * @author Hamza REMMAL (hamza.remmal@epfl.ch)
 * @version 1.0.0
 * @since 1.0.0
 */
public final class Image {

    // DO NOT CHANGE THIS, MORE ON THAT ON WEEK 7
    private Image(){}

    // ============================================================================================
    // ==================================== PIXEL MANIPULATION ====================================
    // ============================================================================================

    /**
     * Build a given pixel value from its respective component
     *
     * @param pixel the construction of the pixel
     * @param argb the respective component of the pixel
     * @param pos the position of the component in the pixel
     * @return packed value of the pixel
     */
    public static int pixelReconstruction(int pixel, byte argb, int pos){
        boolean m = false;
        for (int i = 0; i < 8; ++i){ //iterate on all the bit in argb
            m = Bit.getXthBit(argb, i); //get the bit to the position i position
            pixel = Bit.embedInXthBit(pixel, m, pos+i); //set the bit of the i position
        }
        return pixel;
    }
    
    /**
     * Build a given pixel value from its respective components
     *
     * @param alpha alpha component of the pixel
     * @param red red component of the pixel
     * @param green green component of the pixel
     * @param blue blue component of the pixel
     * @return packed value of the pixel
     */
    public static int argb(byte alpha, byte red, byte green, byte blue){
        int pixel = 0b0;
        pixel = Image.pixelReconstruction(pixel, alpha, 24); //construct the alpha component of the pixel
        pixel = Image.pixelReconstruction(pixel, red, 16); //construct the red component of the pixel
        pixel = Image.pixelReconstruction(pixel, green, 8); //construct the green component of the pixel
        pixel = Image.pixelReconstruction(pixel, blue, 0); //construct the blue component of the pixel
        return pixel;
    }

    /*
     * Extract the wanted part of the pixel
     *
     * @param pixel packed value of the pixel
     * @param pos wanted position in the pixel
     * @return the byte code for the wanted part of the pixel
     */
    public static byte getPixelShorted(int pixel, int pos){
        boolean[] argb = new boolean[8];
        for (int i = 0; i < 8; ++i){ //get all the bit in the pixel
            argb[i] = Bit.getXthBit(pixel, 31-(pos+i));
        }
        byte shorted = Bit.toByte(argb);
        return shorted;
    }

    /**
     * Extract the alpha component of a given pixel
     *
     * @param pixel packed value of the pixel
     * @return the alpha component of the pixel
     */
    public static byte alpha(int pixel){
        return Image.getPixelShorted(pixel, 0); //the alpha component is at position 0 to 7 from the left
    }

    /**
     * Extract the red component of a given pixel
     *
     * @param pixel packed value of the pixel
     * @return the red component of the pixel
     */
    public static byte red(int pixel){
        return Image.getPixelShorted(pixel, 8); //the red component is at the position 8 to 15 from the left
    }

    /**
     * Extract the green component of a given pixel
     *
     * @param pixel packed value of the pixel
     * @return the green component of the pixel
     */
    public static byte green(int pixel){
        return Image.getPixelShorted(pixel, 16); //the green component is at position 16 to 23 from the left
    }

    /**
     * Extract the blue component of a given pixel
     *
     * @param pixel packed value of the pixel
     * @return the blue component of the pixel
     */
    public static byte blue(int pixel){
        return Image.getPixelShorted(pixel, 24); //the blue component is at position 24 to 31 from the left
    }

    /**
     * Compute the gray scale of the given pixel
     *
     * @param pixel packed value of the pixel
     * @return gray scaling of the given pixel
     */
    public static int gray(int pixel){
        int moyenne = 0;
        moyenne += Byte.toUnsignedInt(red(pixel));
        moyenne += Byte.toUnsignedInt(green(pixel));
        moyenne += Byte.toUnsignedInt(blue(pixel));
        moyenne /= 3;
        return moyenne;
    }

    /**
     * Compute the binary representation of a given pixel.
     *
     * @param gray gray scale value of the given pixel
     * @param threshold when to consider a pixel white
     * @return binary representation of a pixel
     */
    public static boolean binary(int gray, int threshold){
        assert (gray <=255);//assure that gray is between 0 and 255
        assert (gray >= 0);
        return gray >= threshold;
    }

    // ============================================================================================
    // =================================== IMAGE MANIPULATION =====================================
    // ============================================================================================

    /**
     * Build the gray scale version of an ARGB image
     *
     * @param image image in ARGB format
     * @return the gray scale version of the image
     */
    public static int[][] toGray(int[][] image){
        Image.assertions(image);
        int[][] grayImage = new int[image.length][image.length > 0 ? image[0].length : 0]; // Creation of a new image array for the grayscale version
        for (int i = 0; i < image.length;++i){  // Iteration over each pixel in the input image
            for (int j = 0; j < image[i].length;++j){
                grayImage[i][j] = Image.gray(image[i][j]); // Conversion of each pixel to grayscale and store in the new image array
            }
        }
        return grayImage;
    }

    /**
     * Build the binary representation of an image from the gray scale version
     *
     * @param image Image in gray scale representation
     * @param threshold Threshold to consider
     * @return binary representation of the image
     */
    public static boolean[][] toBinary(int[][] image, int threshold){
        Image.assertions(image);
        boolean[][] imageBinary = new boolean[image.length][image.length > 0 ? image[0].length : 0];
        for (int i = 0; i < image.length;++i){
            for (int j = 0; j < image[i].length;++j){
                imageBinary[i][j] = Image.binary(image[i][j], threshold);
            }
        }
        return imageBinary;
    }

    /**
     * Build an ARGB image from the gray-scaled image
     * @implNote The result of this method will a gray image, not the original image
     * @param image grayscale image representation
     * @return <b>gray ARGB</b> representation
     */
    public static int[][] fromGray(int[][] image){
        Image.assertions(image);
        int[][] argbImage = new int[image.length][image.length > 0 ? image[0].length : 0];     // Creation of a new ARGB image array
        for (int i = 0; i < image.length; ++i){                         // Iteration over each pixel in the grayscale image
            for (int j = 0; j < image[i].length; ++j){
                int gray = image[i][j];                                 // Get the gray value and convert it to byte
                byte greyByte = (byte)gray;
                argbImage[i][j] = Image.argb((byte)0xFF, greyByte, greyByte, greyByte);     // Use the gray value for all three RGB components and set alpha to maximum (opaque)
            }
        }
        return argbImage;
    }

    /**
     * Build an ARGB image from the binary image
     * @implNote The result of this method will a black and white image, not the original image
     * @param image binary image representation
     * @return <b>black and white ARGB</b> representation
     */
    public static int[][] fromBinary(boolean[][] image){
        Image.assertions(image);
        int[][] grayImage = new int[image.length][image.length > 0 ? image[0].length : 0];             // Creation of a new grayscale image array
        for (int i = 0; i < image.length; ++i){                                 // Iteration over each pixel in the binary image with the same dimensions as the binary image
            for (int j = 0; j < image[i].length; ++j){
                byte value = (byte)(image[i][j] ? 255 : 0);                     // Convert boolean to byte (255 for true/white, 0 for false/black)
                grayImage[i][j] = Image.argb((byte)0xFF, value, value, value);      // Use the byte value for all three RGB components and set alpha to maximum (opaque)
            }
        }
        return grayImage;
    }

// ============================================================================================
// =================================== ASSERTION METHODS ======================================
// ============================================================================================

    /**
     * Assure that the given image is correct
     * @param image Image to assure
     */
    public static void assertions(int[][] image){
        assert image != null; // Check that the image is not null
        if (image.length > 0) {
            assert image[0] != null;
            for (int i = 1; i < image.length; ++i) { //Check that the image has a rectangular shape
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
        assert image != null; // Check that the image is not null
        if (image.length > 0) {
            assert image[0] != null;
            for (int i = 1; i < image.length; ++i) { //Check that the image has a rectangular shape
                assert image[i] != null;
                assert image[i-1].length == image[i].length;
            }
        }
    }
}
