import java.nio.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.zip.Adler32;

/** Blanks R8's "~~R8{...}" marker string in place (zero fill compresses to nothing), then fixes the dex SHA-1 and Adler32. */
public class DexMark {
    public static void main(String[] a) throws Exception {
        Path p = Paths.get(a[0]);
        byte[] d = Files.readAllBytes(p);
        ByteBuffer b = ByteBuffer.wrap(d).order(ByteOrder.LITTLE_ENDIAN);
        int n = b.getInt(56), ids = b.getInt(60);
        int off = -1, q = 0, e = 0;
        for (int i = 0; i < n && off < 0; i++) {
            int o = b.getInt(ids + 4 * i);
            q = o;
            while ((d[q] & 0x80) != 0) q++;
            q++; // skip the uleb128 length
            if (d[q] == '~' && d[q + 1] == '~' && d[q + 2] == 'R' && d[q + 3] == '8') off = o;
        }
        if (off < 0) { System.err.println("DexMark: no ~~R8 marker found in " + p); System.exit(1); }
        e = q; while (d[e] != 0) e++;
        d[off] = 1; d[off + 1] = '~';
        for (int i = off + 2; i <= e; i++) d[i] = 0;
        MessageDigest sha = MessageDigest.getInstance("SHA-1");
        sha.update(d, 32, d.length - 32);
        System.arraycopy(sha.digest(), 0, d, 12, 20);
        Adler32 ad = new Adler32(); ad.update(d, 12, d.length - 12);
        b.putInt(8, (int) ad.getValue());
        Files.write(p, d);
    }
}
