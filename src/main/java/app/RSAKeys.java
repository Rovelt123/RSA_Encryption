package app;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RSAKeys {
    private final int p;
    private final int q;
    private final int n;
    private final int phi;
    private final int e;
    private final int d;
}
