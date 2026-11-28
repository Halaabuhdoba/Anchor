package com.example.anchor;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

public final class DonationStorage {

    private static final String DONATION_PREFS = "AnchorDonations";
    private static final String DONATION_KEY = "donations";

    private static final String USER_PREFS = "AnchorUser";
    private static final String EMAIL_KEY = "currentEmail";
    private static final String ACCOUNTS_KEY = "accounts";

    private DonationStorage() { }

    // بيانات الحسابات

    private static SharedPreferences userPreferences(Context context) {
        return context.getSharedPreferences(
                USER_PREFS,
                Context.MODE_PRIVATE
        );
    }

    private static JSONArray getAccounts(Context context) {
        try {
            String json = userPreferences(context).getString(
                    ACCOUNTS_KEY, "[]"
            );

            return new JSONArray(json == null ? "[]" : json);

        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] bytes = digest.digest(
                    password.getBytes("UTF-8")
            );

            StringBuilder result = new StringBuilder();

            for (byte b : bytes) {
                result.append(String.format(
                        Locale.ROOT, "%02x", b & 0xff
                ));
            }

            return result.toString();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "تعذر معالجة كلمة المرور", e
            );
        }
    }

    public static boolean registerUser(
            Context context,
            String firstName,
            String lastName,
            String email,
            String password,
            String school
    ) {

        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);

        JSONArray accounts = getAccounts(context);

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null) continue;

            String savedEmail = account.optString("email", "")
                    .toLowerCase(Locale.ROOT);

            if (savedEmail.equals(cleanEmail)) {
                return false;
            }
        }

        try {
            JSONObject newAccount = new JSONObject();

            newAccount.put("firstName", firstName);
            newAccount.put("lastName", lastName);
            newAccount.put("email", cleanEmail);
            newAccount.put("passwordHash", hashPassword(password));
            newAccount.put("school", school);

            accounts.put(newAccount);

            userPreferences(context).edit()
                    .putString(ACCOUNTS_KEY, accounts.toString())
                    .apply();

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public static boolean loginUser(
            Context context,
            String email,
            String password
    ) {

        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        String enteredHash = hashPassword(password);

        JSONArray accounts = getAccounts(context);

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null) continue;

            String savedEmail = account.optString("email", "")
                    .toLowerCase(Locale.ROOT);

            String savedPassword = account.optString(
                    "passwordHash", ""
            );

            if (savedEmail.equals(cleanEmail)
                    && savedPassword.equals(enteredHash)) {
                return true;
            }
        }

        return false;
    }

    private static JSONObject getCurrentAccount(Context context) {

        String email = getCurrentEmail(context);

        if (email.isEmpty()) return null;

        JSONArray accounts = getAccounts(context);

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null) continue;

            String savedEmail = account.optString("email", "")
                    .toLowerCase(Locale.ROOT);

            if (savedEmail.equals(email)) {
                return account;
            }
        }

        return null;
    }

    public static String getCurrentName(Context context) {

        JSONObject account = getCurrentAccount(context);

        if (account == null) return "";

        return account.optString("firstName", "") + " "
                + account.optString("lastName", "");
    }

    // جلب اسم صاحب التبرع باستخدام البريد الإلكتروني

    public static String getUserNameByEmail(
            Context context,
            String email
    ) {

        if (email == null || email.trim().isEmpty()) {
            return "غير متوفر";
        }

        String wantedEmail = email.trim().toLowerCase(Locale.ROOT);
        JSONArray accounts = getAccounts(context);

        for (int i = 0; i < accounts.length(); i++) {

            JSONObject account = accounts.optJSONObject(i);

            if (account == null) continue;

            String savedEmail = account.optString("email", "")
                    .trim().toLowerCase(Locale.ROOT);

            if (savedEmail.equals(wantedEmail)) {

                String firstName = account.optString(
                        "firstName", ""
                ).trim();

                String lastName = account.optString(
                        "lastName", ""
                ).trim();

                String fullName = (firstName + " " + lastName).trim();

                return fullName.isEmpty()
                        ? "غير متوفر"
                        : fullName;
            }
        }

        return "غير متوفر";
    }

    public static String getCurrentSchool(Context context) {

        JSONObject account = getCurrentAccount(context);

        if (account == null) return "";

        return account.optString("school", "");
    }

    // الحساب الحالي

    public static String getCurrentEmail(Context context) {

        String email = userPreferences(context).getString(
                EMAIL_KEY, ""
        );

        return email == null
                ? ""
                : email.trim().toLowerCase(Locale.ROOT);
    }

    public static void saveCurrentEmail(
            Context context,
            String email
    ) {

        userPreferences(context).edit()
                .putString(
                        EMAIL_KEY,
                        email == null
                                ? ""
                                : email.trim().toLowerCase(Locale.ROOT)
                )
                .apply();
    }

    public static void clearCurrentEmail(Context context) {

        userPreferences(context).edit()
                .remove(EMAIL_KEY)
                .apply();
    }

    // بيانات التبرعات

    private static SharedPreferences donationPreferences(
            Context context
    ) {

        return context.getSharedPreferences(
                DONATION_PREFS,
                Context.MODE_PRIVATE
        );
    }

    public static JSONArray getDonationArray(Context context) {

        try {
            String json = donationPreferences(context).getString(
                    DONATION_KEY, "[]"
            );

            return new JSONArray(json == null ? "[]" : json);

        } catch (Exception e) {
            return new JSONArray();
        }
    }

    public static void saveDonation(
            Context context,
            String name,
            String category,
            String grade,
            String school,
            String condition,
            String imageUri,
            String ownerEmail
    ) throws Exception {

        if (ownerEmail == null || ownerEmail.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "لا يوجد حساب مسجل حاليًا"
            );
        }

        JSONArray donations = getDonationArray(context);

        JSONObject donation = new JSONObject();

        donation.put("id", UUID.randomUUID().toString());

        donation.put(
                "ownerEmail",
                ownerEmail.trim().toLowerCase(Locale.ROOT)
        );

        donation.put("name", name);
        donation.put("category", category);
        donation.put("grade", grade);
        donation.put("school", school);
        donation.put("condition", condition);
        donation.put("imageUri", imageUri);
        donation.put("date", System.currentTimeMillis());

        donations.put(donation);

        donationPreferences(context).edit()
                .putString(DONATION_KEY, donations.toString())
                .apply();
    }

    public static ArrayList<Item> getAllItems(Context context) {

        ArrayList<Item> items = new ArrayList<>();

        JSONArray donations = getDonationArray(context);

        for (int i = 0; i < donations.length(); i++) {

            try {

                JSONObject donation = donations.getJSONObject(i);

                String id = donation.optString("id", "");
                String ownerEmail = donation.optString("ownerEmail", "");
                String imageUri = donation.optString("imageUri", "");
                String name = donation.optString("name", "");
                String category = donation.optString("category", "");
                String gradeText = donation.optString("grade", "1");
                String school = donation.optString("school", "");
                String condition = donation.optString("condition", "");

                items.add(new Item(
                        id,
                        ownerEmail,
                        imageUri,
                        name,
                        category,
                        condition,
                        extractGrade(gradeText),
                        condition,
                        school,
                        getEmoji(category)
                ));

            } catch (Exception ignored) {
            }
        }

        return items;
    }

    public static ArrayList<Item> getItemsForUser(
            Context context,
            String email
    ) {

        ArrayList<Item> result = new ArrayList<>();

        if (email == null || email.trim().isEmpty()) {
            return result;
        }

        String wantedEmail = email.trim().toLowerCase(Locale.ROOT);

        for (Item item : getAllItems(context)) {

            if (wantedEmail.equals(
                    item.getOwnerEmail().trim().toLowerCase(Locale.ROOT)
            )) {
                result.add(item);
            }
        }

        return result;
    }

    public static boolean deleteDonation(
            Context context,
            String donationId,
            String ownerEmail
    ) {

        if (donationId == null || donationId.trim().isEmpty()
                || ownerEmail == null || ownerEmail.trim().isEmpty()) {
            return false;
        }

        JSONArray oldArray = getDonationArray(context);
        JSONArray newArray = new JSONArray();

        boolean deleted = false;

        String currentEmail = ownerEmail.trim().toLowerCase(Locale.ROOT);

        for (int i = 0; i < oldArray.length(); i++) {

            try {

                JSONObject donation = oldArray.getJSONObject(i);

                String savedId = donation.optString("id", "");

                String savedOwner = donation.optString("ownerEmail", "")
                        .trim().toLowerCase(Locale.ROOT);

                if (!deleted
                        && donationId.equals(savedId)
                        && currentEmail.equals(savedOwner)) {

                    deleted = true;

                } else {

                    newArray.put(donation);
                }

            } catch (Exception ignored) {
            }
        }

        if (deleted) {

            donationPreferences(context).edit()
                    .putString(DONATION_KEY, newArray.toString())
                    .apply();
        }

        return deleted;
    }

    // أدوات مساعدة

    private static int extractGrade(String text) {

        if (text == null) return 1;

        String[] names = {
                "الأول", "الثاني", "الثالث", "الرابع",
                "الخامس", "السادس", "السابع", "الثامن",
                "التاسع", "العاشر", "الحادي عشر", "الثاني عشر"
        };

        for (int i = 0; i < names.length; i++) {

            if (text.contains(names[i])) {
                return i + 1;
            }
        }

        try {

            int number = Integer.parseInt(
                    text.replaceAll("[^0-9]", "")
            );

            if (number >= 1 && number <= 12) {
                return number;
            }

        } catch (Exception ignored) {
        }

        return 1;
    }

    private static String getEmoji(String category) {

        if (category == null) return "📦";

        switch (category) {

            case "الكتب":
                return "📚";

            case "الدفاتر":
                return "📒";

            case "القرطاسية":
                return "✏️";

            case "الملابس المدرسية":
                return "👕";

            case "الحقائب":
                return "🎒";

            default:
                return "📦";
        }
    }
}