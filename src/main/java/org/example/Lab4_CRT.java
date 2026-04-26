package org.example;

import java.math.BigInteger;

public class Lab4_CRT {

    public static BigInteger encrypt(BigInteger m, BigInteger e, BigInteger n) {
        return m.modPow(e, n);
    }

    public static BigInteger decrypt(BigInteger c, BigInteger d, BigInteger n) {
        return c.modPow(d, n);
    }

    public static BigInteger decryptCRT(BigInteger c, BigInteger d, BigInteger p, BigInteger q) {
        BigInteger dp   = d.mod(p.subtract(BigInteger.ONE));
        BigInteger dq   = d.mod(q.subtract(BigInteger.ONE));
        BigInteger m1   = c.modPow(dp, p);
        BigInteger m2   = c.modPow(dq, q);
        BigInteger qInv = q.modInverse(p);
        BigInteger h    = m1.subtract(m2).multiply(qInv).mod(p);
        return m2.add(q.multiply(h));
    }

    public static void main(String[] args) {

        BigInteger p_small = new BigInteger("3");
        BigInteger q_small = new BigInteger("11");
        BigInteger n_small = p_small.multiply(q_small);
        BigInteger e_small = new BigInteger("7");
        BigInteger d_small = new BigInteger("3");
        BigInteger m_small = new BigInteger("2");

        BigInteger c_computed = encrypt(m_small, e_small, n_small);
        System.out.println("Encrypted (should be 29) : " + c_computed);
        System.out.println("Decrypted naive (should be 2) : " + decrypt(c_computed, d_small, n_small));
        System.out.println("Decrypted CRT   (should be 2) : " + decryptCRT(c_computed, d_small, p_small, q_small));

        BigInteger p = new BigInteger("700990111923754015316699208898687017759465251047373581563584030674" +
                "05014103766439096407642566740589476167240163003107654094564419777585" +
                "96911723249283937197");
        BigInteger q = new BigInteger("774335795893310112131016655779622974513274526029828059433591330163" +
                "96291915463620390822274754316826987905130816005634382732912852816045" +
                "71920053537018981049");
        BigInteger d = new BigInteger("440025796762407630099075974911862271212944490903710552884024729337" +
                "01115090818494849406919753651999758059696221357008720146029871934593" +
                "75981303956622865407202941397330782354645151122663390439067110170900" +
                "45261567298046001614794335290859252365582248383168599546072341929103" +
                "91785608644468760862540816486176263425");
        BigInteger n = p.multiply(q);
        BigInteger c = new BigInteger("433090138459746310134528184646906469160941329900238646020195782770" +
                "40349836706466836232007764438904560104517771202546828403519863916792" +
                "82874818684809126579418346460245643185791330705453517467945911565389" +
                "28431272189323011555234184310289093289588335181373558043529028016722" +
                "06213973297898883954838252707899579196");
        BigInteger expected = new BigInteger("2026");

        long t1 = System.nanoTime();
        BigInteger mNaive = decrypt(c, d, n);
        long t2 = System.nanoTime();

        System.out.println("\nNaive result : " + mNaive + " | correct=" + mNaive.equals(expected));
        System.out.printf("Naive time   : %,d ns (%.3f ms)%n", t2 - t1, (t2 - t1) / 1_000_000.0);

        BigInteger dp   = d.mod(p.subtract(BigInteger.ONE));
        BigInteger dq   = d.mod(q.subtract(BigInteger.ONE));
        BigInteger qInv = q.modInverse(p);

        long t3 = System.nanoTime();
        BigInteger m1   = c.modPow(dp, p);
        BigInteger m2   = c.modPow(dq, q);
        BigInteger h    = m1.subtract(m2).multiply(qInv).mod(p);
        BigInteger mCRT = m2.add(q.multiply(h));
        long t4 = System.nanoTime();

        System.out.println("\nCRT result   : " + mCRT + " | correct=" + mCRT.equals(expected));
        System.out.printf("CRT time     : %,d ns (%.3f ms)%n", t4 - t3, (t4 - t3) / 1_000_000.0);
        System.out.printf("Speed-up     : %.2fx%n", (double)(t2 - t1) / (t4 - t3));
    }
}