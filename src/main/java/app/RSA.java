package app;

public class RSA {

    public static int gcd(int a, int b) {
        while (b != 0) {

            int rest = a % b;
            a = b;
            b = rest;

        }

        return a;
    }

    public static RSAKeys generateKeys() {
        int p = 61;
        int q = 53;

        int n = p * q;
        int phi = (p - 1) * (q - 1);

        int e = 2;

        while (gcd(e, phi) != 1) {
            e++;
        }

        int d = 1;

        while (e * d % phi != 1) {
            d++;
        }

        return RSAKeys.builder()
            .p(p)
            .q(q)
            .n(n)
            .phi(phi)
            .e(e)
            .d(d)
            .build();

    }


    public static int modPow(int base, int exponent, int modulus){
        int result = 1;

        while (exponent > 0) {

            if (exponent % 2 == 1) {
                result = (result * base) % modulus;
            }

            base = (base * base) % modulus;
            exponent /= 2;
        }

        return result;
    }

    public static int encrypt(int m, int e, int n) {
        return modPow(m, e, n);
    }

    public static int decrypt(int c, int d, int n) {
        return modPow(c, d, n);
    }

    public static int[] encryptMessage(String message, int e, int n) {
        int[] encrypted = new int[message.length()];

        for (int i = 0; i < message.length(); i++) {
            encrypted[i] = encrypt(message.charAt(i), e, n);
        }

        return encrypted;
    }

    public static String decryptMessage(int[] encrypted, int d, int n) {
        StringBuilder message = new StringBuilder();

        for (int j : encrypted) {
            message.append((char) decrypt(j, d, n));
        }

        return message.toString();
    }
}
