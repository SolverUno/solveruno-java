package uno.solver.tasks;

import java.util.Base64;

/**
 * Image to text: Base64 PNG, JPEG or GIF without a data: prefix.
 *
 * @see <a href="https://solver.uno/en/captcha/image-to-text">https://solver.uno/en/captcha/image-to-text</a>
 */
public final class ImageToText extends BaseTask<ImageToText> {
    public static final String TYPE = "image-to-text";

    public ImageToText(String body) {
        super(TYPE);
        require("body", body);
    }

    public ImageToText caseSensitive(boolean caseSensitive) {
        return set("case", caseSensitive);
    }

    public ImageToText minLength(int minLength) {
        return set("minLength", minLength);
    }

    public ImageToText maxLength(int maxLength) {
        return set("maxLength", maxLength);
    }

    public ImageToText comment(String comment) {
        return set("comment", comment);
    }

    /** Base64-encodes raw image bytes. */
    public static ImageToText fromBytes(byte[] image) {
        if (image == null) {
            throw new NullPointerException("image is required");
        }
        return new ImageToText(Base64.getEncoder().encodeToString(image));
    }
}
