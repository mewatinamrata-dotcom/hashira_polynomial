import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class Solve {
    // Convert value string in given base -> BigInteger
    static BigInteger toBigInt(String value, int base) {
        BigInteger res = BigInteger.ZERO;
        BigInteger b = BigInteger.valueOf(base);
        for (char ch : value.toLowerCase().toCharArray()) {
            int d;
            if (Character.isDigit(ch)) d = ch - '0';
            else d = 10 + (ch - 'a'); // handle hex-like letters
            if (d >= base) throw new IllegalArgumentException("Digit out of range for base " + base);
            res = res.multiply(b).add(BigInteger.valueOf(d));
        }
        return res;
    }

    // Compute binomial coefficient C(n, r)
    static BigInteger binom(int n, int r) {
        if (r < 0 || r > n) return BigInteger.ZERO;
        r = Math.min(r, n - r);
        BigInteger num = BigInteger.ONE, den = BigInteger.ONE;
        for (int i = 1; i <= r; i++) {
            num = num.multiply(BigInteger.valueOf(n - r + i));
            den = den.multiply(BigInteger.valueOf(i));
        }
        return num.divide(den); // exact division
    }

    public static void main(String[] args) throws Exception {
        // Read all input JSON as text
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line.trim());
        }
        String input = sb.toString();

        // Extract n and k
        int n = Integer.parseInt(input.replaceAll(".*\"n\"\\s*:\\s*(\\d+).*", "$1"));
        int k = Integer.parseInt(input.replaceAll(".*\"k\"\\s*:\\s*(\\d+).*", "$1"));

        // Extract first k entries
        List<BigInteger> ys = new ArrayList<>();
        for (int i = 1; i <= k; i++) {
            // Match "i": { "base": "X", "value": "Y" }
            String pattern = "\"" + i + "\"\\s*:\\s*\\{[^}]*\\}";
            String entry = input.replaceAll(".*(" + pattern + ").*", "$1");

            // Extract base and value
            String baseStr = entry.replaceAll(".*\"base\"\\s*:\\s*\"(\\w+)\".*", "$1");
            String valueStr = entry.replaceAll(".*\"value\"\\s*:\\s*\"([^\"]+)\".*", "$1");

            int base = Integer.parseInt(baseStr);
            BigInteger y = toBigInt(valueStr, base);
            ys.add(y);
        }

        // Compute c = sum_{i=1..k} (-1)^(i+1) * C(k,i) * y_i
        BigInteger c = BigInteger.ZERO;
        for (int i = 1; i <= k; i++) {
            BigInteger w = binom(k, i);
            if (i % 2 == 0) w = w.negate(); // (-1)^(i+1)
            c = c.add(w.multiply(ys.get(i - 1)));
        }

        System.out.println(c.toString());
    }
}
