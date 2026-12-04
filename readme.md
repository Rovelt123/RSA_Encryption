## Beregninger

- p = 61 (primtal)
- q = 53 (primtal)
- n = p × q = ***3233***
- φ(n) = (p − 1) × (q − 1) = ***3120***
- e = 7, da gcd(7, 3120) = 1 (Euklids algoritme)
- d = 1783, da (7 × 1783) mod 3120 = 1
- Public key: (7, 3233)
- Private key: (1783, 3233)


## Sådan fungerer systemet

1. Bob genererer nøgler og deler sin public key.
2. Alice krypterer hvert tegn og sender beskeden.
3. Eva opsnapper den krypterede besked uden at få private key.
4. Bob dekrypterer beskeden med sin private key.

Kør `Main.java` for at åbne GUI'en. Klik på **Show RSA calculations** for at se beregningerne trinvis.

Små, faste primtal anvendes til demonstration, ikke sikker kommunikation.
