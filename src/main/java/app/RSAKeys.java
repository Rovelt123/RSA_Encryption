package app;

public class RSAKeys {
    private final int p;
    private final int q;
    private final int n;
    private final int phi;
    private final int e;
    private final int d;

    public RSAKeys(int p, int q, int n, int phi, int e, int d) {
        this.p = p;
        this.q = q;
        this.n = n;
        this.phi = phi;
        this.e = e;
        this.d = d;
    }

    public int getP() {
        return p;
    }

    public int getQ() {
        return q;
    }

    public int getN() {
        return n;
    }

    public int getPhi() {
        return phi;
    }

    public int getE() {
        return e;
    }

    public int getD() {
        return d;
    }
}
