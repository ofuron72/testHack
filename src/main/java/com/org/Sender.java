package com.org;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef.*;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.win32.StdCallLibrary;

import java.io.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Sender {


    public interface User32 extends StdCallLibrary {
        User32 INSTANCE = Native.load("user32", User32.class);

        boolean SetForegroundWindow(HWND hWnd);
        boolean SetFocus(HWND hWnd);
        boolean PostMessageW(HWND hWnd, int msg, WPARAM wParam, LPARAM lParam);
        LRESULT SendMessageW(HWND hWnd, int msg, WPARAM wParam, char[] lParam);
    }

    // --- Константы WinAPI ---
    public static final int WM_CHAR     = 0x0102;
    public static final int WM_SETFOCUS = 0x0007;
    public static final int BM_CLICK    = 0x00F5;

    public static void main(String[] args) throws Exception {
        // 🔹 HWND из Spy++
        long hwndFormValue   = 0x00000000000A0818L; // форма
        long hwndTextBoxVal  = 0x00000000000A0876L; // TextBox
        long hwndButtonVal   = 0x00000000000B0954L; // кнопка

        HWND hwndForm   = new HWND(new Pointer(hwndFormValue));
        HWND hwndText   = new HWND(new Pointer(hwndTextBoxVal));
        HWND hwndButton = new HWND(new Pointer(hwndButtonVal));

        // 🔹 Путь к файлу со строками (одна строка = одно значение)
        File file = new File("src/input.txt");

        if (!file.exists()) {
            System.out.println("❌ Файл input.txt не найден!");
            return;
        }

        List<String> lines = readLines(file);
        System.out.println("📄 Найдено строк для ввода: " + lines.size());

        // --- Активируем форму ---
        User32.INSTANCE.SetForegroundWindow(hwndForm);
        Thread.sleep(500);

        int count = 0;
        for (String text : lines) {
            count++;
            System.out.println("\n▶️ Ввод #" + count + ": " + text);

            // 1️⃣ Устанавливаем фокус в TextBox
            User32.INSTANCE.SendMessageW(hwndText, WM_SETFOCUS, new WPARAM(0), null);
            Thread.sleep(150);

            // 2️⃣ Вводим текст
            typeText(hwndText, text);

            // 3️⃣ Жмём кнопку
            Thread.sleep(300);
            User32.INSTANCE.PostMessageW(hwndButton, BM_CLICK, new WPARAM(0), new LPARAM(0));
            System.out.println("✅ Кнопка нажата!");

            // 4️⃣ Ждём между итерациями
            Thread.sleep(1500);
        }

        System.out.println("\n🎯 Все строки обработаны!");
    }

    /** Вводит строку символ за символом через WM_CHAR */
    private static void typeText(HWND hwnd, String text) throws InterruptedException {
        // Очистим поле перед вводом (если нужно)
        // Можно отправить несколько backspace:
        for (int i = 0; i < 30; i++) {
            User32.INSTANCE.PostMessageW(hwnd, WM_CHAR, new WPARAM(0x0008), new LPARAM(0)); // BACKSPACE
            Thread.sleep(5);
        }

        for (char c : text.toCharArray()) {
            User32.INSTANCE.PostMessageW(hwnd, WM_CHAR, new WPARAM(c), new LPARAM(0));
            Thread.sleep(15);
        }
        System.out.println("✅ Ввод завершён: " + text);
    }

    /** Читает все строки из файла */
    private static List<String> readLines(File file) throws IOException {
        List<String> result = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) result.add(line);
            }
        }
        return result;
    }

}


