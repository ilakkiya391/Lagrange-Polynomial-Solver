import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.JSONObject;
import org.json.JSONTokener;

public class PolynomialSolver {

    static class Point {
        BigInteger x;
        BigInteger y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) {

        try {

            // Read JSON file
            FileReader reader = new FileReader("input.json");
            JSONObject json = new JSONObject(new JSONTokener(reader));

            JSONObject keys = json.getJSONObject("keys");
            int k = keys.getInt("k");

            List<Point> points = new ArrayList<>();

            // Extract points
            for (String key : json.keySet()) {

                if (!key.equals("keys")) {

                    JSONObject obj = json.getJSONObject(key);

                    int base = Integer.parseInt(obj.getString("base"));
                    String value = obj.getString("value");

                    BigInteger x = new BigInteger(key);
                    BigInteger y = new BigInteger(value, base);

                    points.add(new Point(x, y));
                }
            }

            // Sort points by x
            points.sort(Comparator.comparing(p -> p.x));

            // Take first k points
            List<Point> selected = points.subList(0, k);

            BigInteger result = lagrangeAtZero(selected);

            System.out.println("Constant term (P(0)) = " + result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Lagrange interpolation at x = 0
    public static BigInteger lagrangeAtZero(List<Point> points) {

        BigInteger total = BigInteger.ZERO;

        int k = points.size();

        for (int i = 0; i < k; i++) {

            BigInteger numerator = points.get(i).y;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {

                if (i != j) {

                    numerator = numerator.multiply(points.get(j).x.negate());
                    denominator = denominator.multiply(
                            points.get(i).x.subtract(points.get(j).x)
                    );
                }
            }

            total = total.add(numerator.divide(denominator));
        }

        return total;
    }
}