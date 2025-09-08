import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LagrangePolynomial {
    
    public static void main(String[] args) {
        try {
            // Check if JSON file path is provided as command line argument
            String jsonFilePath;
            if (args.length > 0) {
                jsonFilePath = args[0];
            } else {
                // Default to input2.json if no argument provided
                jsonFilePath = "input2.json";
                System.out.println("No file path provided. Using default: " + jsonFilePath);
            }
            
            // Read and parse JSON file
            Map<String, Object> json = readJsonFile(jsonFilePath);
            
            // Extract and validate keys
            int k = extractAndValidateK(json);
            int n = extractAndValidateN(json);
            
            if (n < k) {
                throw new IllegalArgumentException("Not enough roots provided. Need at least " + k + " roots, but only " + n + " provided.");
            }
            
            // Extract roots
            BigInteger[] roots = extractRoots(json, k);
            
            // Calculate constant term using Lagrange interpolation
            BigInteger constant = calculateConstantTerm(roots);
            
            System.out.println(constant);
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static Map<String, Object> readJsonFile(String filePath) throws IOException {
        try {
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            return parseJson(content);
        } catch (FileNotFoundException e) {
            throw new FileNotFoundException("JSON file not found: " + filePath);
        } catch (IOException e) {
            throw new IOException("Error reading JSON file: " + e.getMessage());
        }
    }
    
    private static Map<String, Object> parseJson(String json) {
        Map<String, Object> result = new HashMap<>();
        json = json.trim();
        
        if (!json.startsWith("{") || !json.endsWith("}")) {
            throw new IllegalArgumentException("Invalid JSON format");
        }
        
        // Remove outer braces
        json = json.substring(1, json.length() - 1).trim();
        
        // Simple JSON parser for our specific format
        Pattern pattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\{([^}]+)\\}");
        Matcher matcher = pattern.matcher(json);
        
        while (matcher.find()) {
            String key = matcher.group(1);
            String valueContent = matcher.group(2);
            
            if ("keys".equals(key)) {
                result.put(key, parseKeysObject(valueContent));
            } else {
                result.put(key, parseRootObject(valueContent));
            }
        }
        
        return result;
    }
    
    private static Map<String, Object> parseKeysObject(String content) {
        Map<String, Object> keys = new HashMap<>();
        
        Pattern pattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*([0-9]+)");
        Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            String key = matcher.group(1);
            int value = Integer.parseInt(matcher.group(2));
            keys.put(key, value);
        }
        
        return keys;
    }
    
    private static Map<String, Object> parseRootObject(String content) {
        Map<String, Object> root = new HashMap<>();
        
        Pattern pattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);
            root.put(key, value);
        }
        
        return root;
    }
    
    private static int extractAndValidateK(Map<String, Object> json) {
        try {
            if (!json.containsKey("keys")) {
                throw new IllegalArgumentException("JSON file must contain 'keys' object");
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> keys = (Map<String, Object>) json.get("keys");
            if (!keys.containsKey("k")) {
                throw new IllegalArgumentException("'keys' object must contain 'k' field");
            }
            
            int k = (Integer) keys.get("k");
            if (k <= 0) {
                throw new IllegalArgumentException("'k' must be a positive integer");
            }
            
            return k;
        } catch (Exception e) {
            throw new IllegalArgumentException("Error extracting 'k' from JSON: " + e.getMessage());
        }
    }
    
    private static int extractAndValidateN(Map<String, Object> json) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> keys = (Map<String, Object>) json.get("keys");
            if (!keys.containsKey("n")) {
                throw new IllegalArgumentException("'keys' object must contain 'n' field");
            }
            
            int n = (Integer) keys.get("n");
            if (n <= 0) {
                throw new IllegalArgumentException("'n' must be a positive integer");
            }
            
            return n;
        } catch (Exception e) {
            throw new IllegalArgumentException("Error extracting 'n' from JSON: " + e.getMessage());
        }
    }
    
    private static BigInteger[] extractRoots(Map<String, Object> json, int k) {
        BigInteger[] roots = new BigInteger[k];
        
        for (int i = 1; i <= k; i++) {
            try {
                String rootKey = String.valueOf(i);
                if (!json.containsKey(rootKey)) {
                    throw new IllegalArgumentException("Root " + i + " not found in JSON");
                }
                
                @SuppressWarnings("unchecked")
                Map<String, Object> root = (Map<String, Object>) json.get(rootKey);
                
                if (!root.containsKey("base")) {
                    throw new IllegalArgumentException("Root " + i + " missing 'base' field");
                }
                if (!root.containsKey("value")) {
                    throw new IllegalArgumentException("Root " + i + " missing 'value' field");
                }
                
                int base = Integer.parseInt((String) root.get("base"));
                String value = (String) root.get("value");
                
                // Validate base
                if (base < 2 || base > 36) {
                    throw new IllegalArgumentException("Base must be between 2 and 36 for root " + i + ", got: " + base);
                }
                
                // Validate value string
                if (value == null || value.trim().isEmpty()) {
                    throw new IllegalArgumentException("Value cannot be empty for root " + i);
                }
                
                // Convert to BigInteger
                try {
                    roots[i - 1] = new BigInteger(value, base);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid number format for root " + i + " in base " + base + ": " + value);
                }
                
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid base format for root " + i + ": " + e.getMessage());
            }
        }
        
        return roots;
    }
    
    private static BigInteger calculateConstantTerm(BigInteger[] roots) {
        BigInteger constant = BigInteger.ZERO;
        int k = roots.length;
        
        for (int i = 0; i < k; i++) {
            BigInteger yi = roots[i];
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            
            for (int j = 0; j < k; j++) {
                if (i == j) {
                    continue;
                }
                // x coordinates are indices 1..k
                int xj = j + 1;
                int xiMinusXj = (i + 1) - xj;
                numerator = numerator.multiply(BigInteger.valueOf(-xj)); // (0 - xj)
                denominator = denominator.multiply(BigInteger.valueOf(xiMinusXj)); // (xi - xj)
            }
            
            if (denominator.equals(BigInteger.ZERO)) {
                throw new ArithmeticException("Division by zero detected in Lagrange basis computation.");
            }
            
            BigInteger term = yi.multiply(numerator).divide(denominator);
            constant = constant.add(term);
        }
        
        return constant;
    }
}
