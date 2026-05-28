package com.example.util;

import java.util.regex.Pattern;

public class Validator {

    // Валидация названия контрагента
    public static boolean isValidContractorName(String name) {
        return name != null && !name.trim().isEmpty() && name.trim().length() >= 2;
    }

    // Валидация email
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true; // Email необязателен
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email.trim()).matches();
    }

    // Валидация телефона
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true; // Телефон необязателен
        }
        // Российские номера: +7, 8, 9, с пробелами, скобками, дефисами
        String phoneRegex = "^(\\+7|8)?[\\s\\-]?\\(?\\d{3}\\)?[\\s\\-]?\\d{3}[\\s\\-]?\\d{2}[\\s\\-]?\\d{2}$";
        Pattern pattern = Pattern.compile(phoneRegex);
        return pattern.matcher(phone.trim()).matches();
    }

    // Валидация кода тары
    public static boolean isValidContainerCode(String code) {
        return code != null && !code.trim().isEmpty() && code.trim().length() >= 3;
    }

    // Валидация типа тары
    public static boolean isValidContainerType(String type) {
        return type != null && !type.trim().isEmpty();
    }

    // Валидация вместимости
    public static boolean isValidCapacity(String capacityStr) {
        if (capacityStr == null || capacityStr.trim().isEmpty()) {
            return true; // Необязательно
        }
        try {
            double capacity = Double.parseDouble(capacityStr.trim());
            return capacity > 0 && capacity < 100000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Валидация количества (для движения тары)
    public static boolean isValidQuantity(String quantityStr) {
        if (quantityStr == null || quantityStr.trim().isEmpty()) {
            return false;
        }
        try {
            int quantity = Integer.parseInt(quantityStr.trim());
            return quantity > 0 && quantity <= 10000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Валидация даты движения
    public static boolean isValidMovementDate(java.time.LocalDate date) {
        return date != null && !date.isAfter(java.time.LocalDate.now().plusDays(365));
    }

    // Проверка что контрагент выбран
    public static boolean isContractorSelected(Object contractor) {
        return contractor != null;
    }

    // Проверка что тара выбрана
    public static boolean isContainerSelected(Object container) {
        return container != null;
    }

    // Проверка что отправитель и получатель разные
    public static boolean areDifferentContractors(Object from, Object to) {
        if (from == null || to == null) return false;
        return !from.equals(to);
    }

    // Универсальный метод получения сообщения об ошибке
    public static String getValidationMessage(String fieldName, String errorType) {
        switch (errorType) {
            case "empty":
                return "Поле \"" + fieldName + "\" обязательно для заполнения!";
            case "minLength":
                return "Поле \"" + fieldName + "\" должно содержать минимум 2 символа!";
            case "email":
                return "Неверный формат email! Пример: user@domain.com";
            case "phone":
                return "Неверный формат телефона! Пример: +7(999)123-45-67 или 89161234567";
            case "capacity":
                return "Вместимость должна быть положительным числом (0.1 - 99999)";
            case "quantity":
                return "Количество должно быть целым положительным числом (1 - 10000)";
            case "positive":
                return "Значение должно быть больше 0!";
            case "sameContractor":
                return "Отправитель и получатель не могут быть одинаковыми!";
            case "futureDate":
                return "Дата не может быть позже чем на год вперед!";
            default:
                return "Ошибка валидации!";
        }
    }
}