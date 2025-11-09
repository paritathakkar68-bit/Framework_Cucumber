package testutils;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class PasswordGenerator
{
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstruvwxyz";
    private static final String DIGIT = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()";

    public static String generatePassword(int length)
    {
        SecureRandom random = new SecureRandom();
        List<Character> password = new ArrayList<>();

        // ATLEAST ONE OF EACH
        password.add(UPPER.charAt(random.nextInt(UPPER.length())));
        password.add(LOWER.charAt(random.nextInt(LOWER.length())));
        password.add(DIGIT.charAt(random.nextInt(DIGIT.length())));
        password.add(SPECIAL.charAt(random.nextInt(SPECIAL.length())));

        String allChars = UPPER + LOWER+DIGIT+SPECIAL;
        return  allChars;
    }
}
