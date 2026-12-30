package com.example.turnwise;

public class UserStore {
    public static final String ROLE_USER = "user";
    public static final String ROLE_DOCTOR = "doctor";

    public static final String DEMO_USER_NAME = "Munaza Manzoor";
    public static final String DEMO_USER_EMAIL = "user@turnwise.com";
    public static final String DEMO_DOCTOR_NAME = "Dr. Ahmed";
    public static final String DEMO_DOCTOR_EMAIL = "doctor@turnwise.com";
    public static final String DEMO_PASSWORD = "123456";

    public static String name = DEMO_USER_NAME;
    public static String email = DEMO_USER_EMAIL;
    public static String password = DEMO_PASSWORD;
    public static String role = ROLE_USER;

    private static String demoUserPassword = DEMO_PASSWORD;
    private static String demoDoctorPassword = DEMO_PASSWORD;
    private static String registeredName = "";
    private static String registeredEmail = "";
    private static String registeredPassword = "";
    private static String registeredRole = ROLE_USER;
    private static String recoveryEmail = "";

    public static boolean authenticate(String email, String password) {
        if (DEMO_USER_EMAIL.equalsIgnoreCase(email) && demoUserPassword.equals(password)) {
            activate(DEMO_USER_NAME, DEMO_USER_EMAIL, demoUserPassword, ROLE_USER);
            return true;
        }
        if (DEMO_DOCTOR_EMAIL.equalsIgnoreCase(email) && demoDoctorPassword.equals(password)) {
            activate(DEMO_DOCTOR_NAME, DEMO_DOCTOR_EMAIL, demoDoctorPassword, ROLE_DOCTOR);
            return true;
        }
        if (!registeredEmail.isEmpty() && registeredEmail.equalsIgnoreCase(email)
                && registeredPassword.equals(password)) {
            activate(registeredName, registeredEmail, registeredPassword, registeredRole);
            return true;
        }
        return false;
    }

    public static boolean register(String name, String email, String password, String role) {
        if (accountExists(email)) {
            return false;
        }
        registeredName = name.trim();
        registeredEmail = email.trim();
        registeredPassword = password;
        registeredRole = ROLE_DOCTOR.equals(role) ? ROLE_DOCTOR : ROLE_USER;
        return true;
    }

    public static boolean accountExists(String email) {
        return DEMO_USER_EMAIL.equalsIgnoreCase(email)
                || DEMO_DOCTOR_EMAIL.equalsIgnoreCase(email)
                || (!registeredEmail.isEmpty() && registeredEmail.equalsIgnoreCase(email));
    }

    public static void setRecoveryEmail(String email) {
        recoveryEmail = email.trim();
    }

    public static String getRecoveryEmail() {
        return recoveryEmail;
    }

    public static boolean updatePassword(String email, String newPassword) {
        if (DEMO_USER_EMAIL.equalsIgnoreCase(email)) {
            demoUserPassword = newPassword;
        } else if (DEMO_DOCTOR_EMAIL.equalsIgnoreCase(email)) {
            demoDoctorPassword = newPassword;
        } else if (!registeredEmail.isEmpty() && registeredEmail.equalsIgnoreCase(email)) {
            registeredPassword = newPassword;
        } else {
            return false;
        }
        if (recoveryEmail.equalsIgnoreCase(email)) {
            recoveryEmail = "";
        }
        if (UserStore.email.equalsIgnoreCase(email)) {
            UserStore.password = newPassword;
        }
        return true;
    }

    public static boolean isDoctor() {
        return ROLE_DOCTOR.equals(role);
    }

    private static void activate(String name, String email, String password, String role) {
        UserStore.name = name;
        UserStore.email = email;
        UserStore.password = password;
        UserStore.role = role;
    }
}