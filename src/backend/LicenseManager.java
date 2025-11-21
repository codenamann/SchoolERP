package backend;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

public class LicenseManager {
    private static final String CONFIG_FILE = "data/sys_config.dat";
    private static final String SECRET_KEY = "Skynet"; // CHANGE THIS!
    private static final int TRIAL_DAYS = 60;

    private boolean isUnlocked = false;
    private boolean isTrialExpired = false;

    public LicenseManager() {
        checkStatus();
    }

    private void checkStatus() {
        File f = new File(CONFIG_FILE);
        Properties props = new Properties();

        try {
            if (!f.exists()) {
                // First run: Set install date
                f.getParentFile().mkdirs();
                props.setProperty("install_date", LocalDate.now().toString());
                props.setProperty("status", "TRIAL");
                saveConfig(props);
            } else {
                try (FileInputStream in = new FileInputStream(f)) {
                    props.load(in);
                }
            }

            String status = props.getProperty("status");
            if ("LIFETIME".equals(status)) {
                isUnlocked = true;
            } else {
                // Check dates
                String installDateStr = props.getProperty("install_date");
                LocalDate installDate = LocalDate.parse(installDateStr);
                LocalDate expireDate = installDate.plusDays(TRIAL_DAYS);

                if (LocalDate.now().isAfter(expireDate)) {
                    isTrialExpired = true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean canWriteData() {
        // If unlocked, allowed. If trial active, allowed. If trial expired, DENIED.
        return isUnlocked || !isTrialExpired;
    }

    public String getTrialMessage() {
        if (isUnlocked) return "License: Premium Lifetime";
        if (isTrialExpired) return "TRIAL EXPIRED. READ-ONLY MODE.";
        return "Trial Version (" + TRIAL_DAYS + " Days Limit)";
    }

    public boolean attemptUnlock(String inputPass) {
        if (SECRET_KEY.equals(inputPass)) {
            Properties props = new Properties();
            props.setProperty("install_date", LocalDate.now().toString()); // irrelevant now
            props.setProperty("status", "LIFETIME");
            saveConfig(props);
            isUnlocked = true;
            isTrialExpired = false;
            return true;
        }
        return false;
    }

    private void saveConfig(Properties props) {
        try (FileOutputStream out = new FileOutputStream(CONFIG_FILE)) {
            props.store(out, "System Configuration");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}