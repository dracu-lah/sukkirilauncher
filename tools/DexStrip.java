import java.nio.*;
import java.nio.file.*;
import java.util.*;

/**
 * Removes the debug_info section from a dex (R8 leaves "line=0" and "this" local tables, about 1.5 KB):
 * zeroes every code_item.debug_info_off, cuts the section, and fixes every offset that points past it.
 * Run before DexMark, which fixes the checksum and signature. Fails loudly on a layout it does not know.
 */
public class DexStrip {
    static ByteBuffer b;
    static int end, len;

    static int sh(int v) { return v >= end ? v - len : v; }

    static void fix(int pos) { int v = b.getInt(pos); if (v != 0) b.putInt(pos, sh(v)); }

    static int uleb(byte[] d, int[] p) {
        int r = 0, s = 0, c;
        do { c = d[p[0]++] & 255; r |= (c & 127) << s; s += 7; } while ((c & 128) != 0);
        return r;
    }

    public static void main(String[] a) throws Exception {
        Path path = Paths.get(a[0]);
        byte[] d = Files.readAllBytes(path);
        b = ByteBuffer.wrap(d).order(ByteOrder.LITTLE_ENDIAN);
        int mapOff = b.getInt(52), n = b.getInt(mapOff);
        int[] type = new int[n], size = new int[n], off = new int[n];
        for (int i = 0; i < n; i++) { type[i] = b.getShort(mapOff + 4 + 12 * i) & 0xffff; size[i] = b.getInt(mapOff + 8 + 12 * i); off[i] = b.getInt(mapOff + 12 + 12 * i); }
        int di = -1;
        for (int i = 0; i < n; i++) {
            if (type[i] == 0x2003) di = i;
            if (type[i] >= 0x1002 && type[i] <= 0x1006 || type[i] == 0x2004 || type[i] == 0x2006) { System.err.println("DexStrip: unsupported section " + Integer.toHexString(type[i])); System.exit(1); }
        }
        if (di < 0) return;
        if (di + 1 >= n || off[di + 1] <= off[di] || mapOff != off[n - 1]) { System.err.println("DexStrip: unexpected layout"); System.exit(1); }
        int start = off[di]; end = off[di + 1];
        int astart = (start + 3) & ~3; // the section after debug_info is 4-aligned; keep zero padding up to it
        len = end - astart;
        if (len < 0 || len % 4 != 0 || (end & 3) != 0) { System.err.println("DexStrip: section not 4-aligned"); System.exit(1); }
        // 1. zero debug_info_off in every code item (found through class data).
        int cdo = b.getInt(100), cds = b.getInt(96);
        for (int c = 0; c < cds; c++) {
            int data = b.getInt(cdo + 32 * c + 24);
            if (data == 0) continue;
            int[] p = {data};
            int[] s = new int[4];
            for (int k = 0; k < 4; k++) s[k] = uleb(d, p);
            for (int k = 0; k < 4; k++) for (int j = 0; j < s[k]; j++) {
                uleb(d, p); uleb(d, p);
                if (k >= 2) { int code = uleb(d, p); if (code != 0) { if (code >= start) { System.err.println("DexStrip: code after debug info"); System.exit(1); } b.putInt(code + 8, 0); } }
            }
        }
        // 2. shift every offset that points past the removed section.
        int sids = b.getInt(60), sn = b.getInt(56);
        for (int i = 0; i < sn; i++) fix(sids + 4 * i);
        int pr = b.getInt(76), pn = b.getInt(72);
        for (int i = 0; i < pn; i++) fix(pr + 12 * i + 8);
        for (int c = 0; c < cds; c++) for (int f : new int[]{12, 16, 24, 28}) fix(cdo + 32 * c + f);
        // 3. rebuild: bytes before the section, bytes after it up to the map, zero pad to 4, map without the debug entry.
        int tailLen = mapOff - end;
        int newMapOff = (astart + tailLen + 3) & ~3;
        ByteBuffer o = ByteBuffer.allocate(newMapOff + 4 + 12 * (n - 1)).order(ByteOrder.LITTLE_ENDIAN);
        o.put(d, 0, start); o.position(astart); o.put(d, end, tailLen);
        o.position(newMapOff); o.putInt(n - 1);
        for (int i = 0; i < n; i++) {
            if (i == di) continue;
            o.putShort((short) type[i]); o.putShort((short) 0); o.putInt(size[i]); o.putInt(type[i] == 0x1000 ? newMapOff : sh(off[i]));
        }
        o.putInt(32, o.capacity()); o.putInt(52, newMapOff);
        o.putInt(104, o.capacity() - b.getInt(108));
        Files.write(path, o.array());
    }
}
