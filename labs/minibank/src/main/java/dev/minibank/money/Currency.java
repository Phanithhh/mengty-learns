package dev.minibank.money;

/** The currency decides how many decimals an amount may have. */
public enum Currency {
    USD(2),
    KHR(0);

    private final int scale;

    Currency(int scale) {
        this.scale = scale;
    }

    public int scale() {
        return scale;
    }
}
