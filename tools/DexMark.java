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
        int off = b.getInt(ids + 4 * (n - 1)); // sorted, so the "~~R8" marker is the last string
        int q = off;
        while ((d[q] & 0x80) != 0) q++;
        q++; // skip the uleb128 length
        if (d[q] != '~' || d[q + 1] != '~' || d[q + 2] != 'R') { System.out.println("no marker"); return; }
        int e = q; while (d[e] != 0) e++;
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
