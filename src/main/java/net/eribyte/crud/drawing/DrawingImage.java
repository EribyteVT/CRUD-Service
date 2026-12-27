package net.eribyte.crud.drawing;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class DrawingImage {

    //has to match the canvas size in the website's drawing.html, otherwise EVIL people are using it
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    
    public static byte[] clean(byte[] upload) throws IOException {
        ImageReader reader = ImageIO.getImageReadersByFormatName("png").next();

        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(upload))) {
            reader.setInput(input);

            //checked before decoding
            if(reader.getWidth(0) != WIDTH || reader.getHeight(0) != HEIGHT){
                throw new IOException("Drawing is not " + WIDTH + "x" + HEIGHT);
            }

            BufferedImage image = reader.read(0);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, "png", output);
            return output.toByteArray();
        }
        finally {
            reader.dispose();
        }
    }
}
