import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneratePassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "admin123";
        String encoded = encoder.encode(password);
        System.out.println("Password: " + password);
        System.out.println("Encoded: " + encoded);
        
        // 验证
        boolean matches = encoder.matches(password, encoded);
        System.out.println("Matches: " + matches);
        
        // 验证现有的哈希
        String existingHash = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyF5bB4M4jM8nQ8tDg2OHRnDUW2";
        boolean matchesExisting = encoder.matches(password, existingHash);
        System.out.println("Matches existing: " + matchesExisting);
    }
}